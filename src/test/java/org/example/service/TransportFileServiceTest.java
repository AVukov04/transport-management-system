package org.example.service;

import org.example.DatabaseTest;
import org.example.TestData;
import org.example.dto.TransportFileDto;
import org.example.entity.Client;
import org.example.entity.Company;
import org.example.entity.Employee;
import org.example.entity.Transport;
import org.example.entity.Vehicle;
import org.example.enums.Qualification;
import org.example.enums.Role;
import org.example.enums.VehicleType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TransportFileServiceTest extends DatabaseTest {

    private static final String[] COLUMNS = {"id", "departureLocation", "destination", "departureDate",
            "arrivalDate", "price", "transportType", "cargoWeight", "passengerCount", "cargoDescription", "paid",
            "company", "client", "driver", "vehicle"};

    @TempDir
    Path folder;

    private Company company;
    private Client client;
    private Employee driver;

    @BeforeEach
    void createCompanyWithDriver() {
        company = TestData.saveCompany("office@example.com");
        client = TestData.saveClient();
        driver = TestData.saveEmployee(company, Role.DRIVER, Qualification.PASSENGER_OVER_12);
    }

    @Test
    void transportsAreReadBackAsTheyWereSaved() {
        Vehicle truck = TestData.saveVehicle(company, "CA1234AB", VehicleType.TRUCK, 20);
        Vehicle bus = TestData.saveVehicle(company, "CB5678CD", VehicleType.BUS, 50);
        Transport cargo = TestData.newCargoTransport(day(10), day(12), 1500);
        cargo.setDestination("Veliko Tarnovo, center");
        cargo.setCargoDescription("Glass \"fragile\"\nkeep upright");
        save(cargo, truck);
        TransportService.setPaid(cargo.getId(), true);
        Transport passengers = save(TestData.newPassengerTransport(day(15), day(15), 40), bus);
        Path file = folder.resolve("transports.csv");

        assertEquals(2, TransportFileService.exportTransports(file));
        Map<String, TransportFileDto> read = byId(TransportFileService.readTransports(file));

        TransportFileDto readCargo = read.get(String.valueOf(cargo.getId()));
        assertEquals("Sofia", readCargo.getDepartureLocation());
        assertEquals("Veliko Tarnovo, center", readCargo.getDestination());
        assertEquals("2026-03-10", readCargo.getDepartureDate());
        assertEquals("2026-03-12", readCargo.getArrivalDate());
        assertEquals("500.00", readCargo.getPrice());
        assertEquals("CARGO", readCargo.getTransportType());
        assertEquals("1500.0", readCargo.getCargoWeight());
        assertEquals("", readCargo.getPassengerCount());
        assertEquals("Glass \"fragile\"\nkeep upright", readCargo.getCargoDescription());
        assertEquals("true", readCargo.getPaid());
        assertEquals("Trans Express", readCargo.getCompany());
        assertEquals("Maria Petrova", readCargo.getClient());
        assertEquals("Ivan Ivanov", readCargo.getDriver());
        assertEquals("CA1234AB", readCargo.getVehicle());

        TransportFileDto readPassengers = read.get(String.valueOf(passengers.getId()));
        assertEquals("PASSENGER", readPassengers.getTransportType());
        assertEquals("", readPassengers.getCargoWeight());
        assertEquals("40", readPassengers.getPassengerCount());
        assertEquals("false", readPassengers.getPaid());
        assertEquals("CB5678CD", readPassengers.getVehicle());
    }

    @Test
    void fileIsClosedAfterSaving() {
        save(TestData.newCargoTransport(day(10), day(12), 1000),
                TestData.saveVehicle(company, "CA1234AB", VehicleType.TRUCK, 20));
        SpyWriter writer = new SpyWriter(false);

        TransportFileService.writeTransports(TransportService.getTransports(), writer);

        assertTrue(writer.closed);
        assertTrue(writer.text.toString().contains("CA1234AB"));
    }

    @Test
    void fileIsClosedWhenSavingFails() {
        SpyWriter writer = new SpyWriter(true);

        UncheckedIOException error = assertThrows(UncheckedIOException.class,
                () -> TransportFileService.writeTransports(List.of(), writer));
        assertEquals("The file could not be written: disk is full", error.getMessage());
        assertTrue(writer.closed);
    }

    @Test
    void fileIsClosedAfterReading() {
        SpyReader reader = new SpyReader(String.join(",", COLUMNS) + "\n");

        assertTrue(TransportFileService.readTransports(reader).isEmpty());
        assertTrue(reader.closed);
    }

    @Test
    void fileIsClosedWhenReadingFails() {
        SpyReader reader = new SpyReader("name,age\nIvan,30\n");

        assertRejected("The file is not a transports file!", () -> TransportFileService.readTransports(reader));
        assertTrue(reader.closed);
    }

    @Test
    void fileIsClosedWhenTheDiskFailsWhileReading() {
        SpyReader reader = new SpyReader(String.join(",", COLUMNS) + "\n", true);

        UncheckedIOException error = assertThrows(UncheckedIOException.class,
                () -> TransportFileService.readTransports(reader));
        assertEquals("The file could not be read: device error", error.getMessage());
        assertTrue(reader.closed);
    }

    @Test
    void valuesThatExcelRunsAsFormulasAreSavedAsText() throws IOException {
        Vehicle truck = TestData.saveVehicle(company, "CA1234AB", VehicleType.TRUCK, 20);
        Transport transport = TestData.newCargoTransport(day(10), day(12), 1000);
        transport.setDestination("+Varna");
        transport.setCargoDescription("=HYPERLINK(\"http://example.com\")");
        save(transport, truck);
        Path file = folder.resolve("transports.csv");

        TransportFileService.exportTransports(file);

        String text = Files.readString(file);
        assertTrue(text.contains(",'+Varna,"));
        assertTrue(text.contains("\"'=HYPERLINK(\"\"http://example.com\"\")\""));
        TransportFileDto read = TransportFileService.readTransports(file).getFirst();
        assertEquals("+Varna", read.getDestination());
        assertEquals("=HYPERLINK(\"http://example.com\")", read.getCargoDescription());
    }

    @Test
    void valueStartingWithAnApostropheIsReadBackUnchanged() {
        Vehicle truck = TestData.saveVehicle(company, "CA1234AB", VehicleType.TRUCK, 20);
        Transport transport = TestData.newCargoTransport(day(10), day(12), 1000);
        transport.setCargoDescription("'Special' boxes");
        save(transport, truck);
        Path file = folder.resolve("transports.csv");

        TransportFileService.exportTransports(file);

        assertEquals("'Special' boxes", TransportFileService.readTransports(file).getFirst().getCargoDescription());
    }

    @Test
    void savedFileStartsWithByteOrderMarkForExcel() throws IOException {
        Path file = folder.resolve("transports.csv");

        TransportFileService.exportTransports(file);

        assertTrue(Files.readString(file).startsWith("\uFEFFid,departureLocation,"));
    }

    @Test
    void columnsInAnotherOrderAreAccepted() throws IOException {
        Path file = Files.writeString(folder.resolve("reordered.csv"),
                "destination,id,departureLocation,departureDate,arrivalDate,price,transportType,cargoWeight,"
                        + "passengerCount,cargoDescription,paid,company,client,driver,vehicle\n"
                        + "Varna,7,Sofia,2026-03-10,2026-03-12,500.00,CARGO,1000.0,,Furniture,false,"
                        + "Trans Express,Maria Petrova,Ivan Ivanov,CA1234AB\n");

        TransportFileDto transport = TransportFileService.readTransports(file).getFirst();

        assertEquals("7", transport.getId());
        assertEquals("Varna", transport.getDestination());
        assertEquals("Sofia", transport.getDepartureLocation());
    }

    @Test
    void largeNumbersAreSavedWithoutExponent() {
        Vehicle bigTruck = TestData.saveVehicle(company, "CA9999AB", VehicleType.TRUCK, 20000);
        save(TestData.newCargoTransport(day(10), day(12), 20_000_000), bigTruck);
        Path file = folder.resolve("transports.csv");

        TransportFileService.exportTransports(file);

        assertEquals("20000000", TransportFileService.readTransports(file).getFirst().getCargoWeight());
    }

    @Test
    void noTransportsGiveAFileWithOnlyTheHeader() {
        Path file = folder.resolve("empty.csv");

        assertEquals(0, TransportFileService.exportTransports(file));
        assertTrue(TransportFileService.readTransports(file).isEmpty());
    }

    @Test
    void emptyFileIsRejected() throws IOException {
        Path file = Files.writeString(folder.resolve("empty.csv"), "");

        assertRejected("The file is not a transports file!", () -> TransportFileService.readTransports(file));
    }

    @Test
    void fileWithOtherColumnsIsRejected() throws IOException {
        Path file = Files.writeString(folder.resolve("other.csv"), "name,age\nIvan,30\n");

        assertRejected("The file is not a transports file!", () -> TransportFileService.readTransports(file));
    }

    @Test
    void rowWithMissingValuesIsRejected() throws IOException {
        Path file = folder.resolve("broken.csv");
        TransportFileService.exportTransports(file);
        Files.writeString(file, "1,Sofia,Varna\n", StandardOpenOption.APPEND);

        assertRejected("Invalid file format in row 1!", () -> TransportFileService.readTransports(file));
    }

    @Test
    void columnGivenTwiceIsRejected() throws IOException {
        Path file = Files.writeString(folder.resolve("twice.csv"), String.join(",", COLUMNS) + ",id\n");

        assertRejected("The file is not a transports file!", () -> TransportFileService.readTransports(file));
    }

    @Test
    void headerWithAnEmptyColumnIsRejected() throws IOException {
        Path file = Files.writeString(folder.resolve("trailing.csv"), String.join(",", COLUMNS) + ",\n");

        assertRejected("The file is not a transports file!", () -> TransportFileService.readTransports(file));
    }

    @Test
    void fileSeparatedWithSemicolonsIsRejected() throws IOException {
        Path file = Files.writeString(folder.resolve("excel.csv"), String.join(";", COLUMNS) + "\n");

        assertRejected("The values in the file are separated with ; instead of commas!",
                () -> TransportFileService.readTransports(file));
    }

    @Test
    void fileNotInUtf8IsRejected() throws IOException {
        Path file = folder.resolve("cp1251.csv");
        Files.writeString(file, String.join(",", COLUMNS) + "\n"
                + "1,София,Варна,2026-03-10,2026-03-12,500.00,CARGO,1000.0,,Мебели,false,"
                + "Транс,Мария Петрова,Иван Иванов,CA1234AB\n", Charset.forName("windows-1251"));

        assertRejected("The file is not saved in UTF-8 encoding!", () -> TransportFileService.readTransports(file));
    }

    @Test
    void missingFileIsRejected() {
        Path file = folder.resolve("missing.csv");

        assertRejected("The file " + file.toAbsolutePath() + " does not exist!",
                () -> TransportFileService.readTransports(file));
    }

    @Test
    void savingToAMissingFolderIsRejected() {
        Path file = folder.resolve("missing").resolve("transports.csv");

        assertRejected("The folder " + file.toAbsolutePath().getParent() + " does not exist!",
                () -> TransportFileService.exportTransports(file));
    }

    @Test
    void folderIsRejectedInsteadOfAFile() {
        String message = folder.toAbsolutePath() + " is a folder, not a file!";

        assertRejected(message, () -> TransportFileService.readTransports(folder));
        assertRejected(message, () -> TransportFileService.exportTransports(folder));
    }

    private Transport save(Transport transport, Vehicle vehicle) {
        TransportService.createTransport(transport, company.getId(), client.getId(), driver.getId(), vehicle.getId());
        return transport;
    }

    private static LocalDate day(int dayOfMonth) {
        return LocalDate.of(2026, 3, dayOfMonth);
    }

    private static Map<String, TransportFileDto> byId(List<TransportFileDto> transports) {
        return transports.stream().collect(Collectors.toMap(TransportFileDto::getId, Function.identity()));
    }

    // remembers whether it was closed; can also fail like a full disk
    private static class SpyWriter extends Writer {
        final StringBuilder text = new StringBuilder();
        final boolean failing;
        boolean closed;

        SpyWriter(boolean failing) {
            this.failing = failing;
        }

        @Override
        public void write(char[] chars, int offset, int length) throws IOException {
            if (failing) {
                throw new IOException("disk is full");
            }
            text.append(chars, offset, length);
        }

        @Override
        public void flush() {
        }

        @Override
        public void close() {
            closed = true;
        }
    }

    // remembers whether it was closed; can also fail after the header like a broken disk
    private static class SpyReader extends BufferedReader {
        final boolean failing;
        boolean closed;

        SpyReader(String text) {
            this(text, false);
        }

        SpyReader(String text, boolean failing) {
            super(new StringReader(text));
            this.failing = failing;
        }

        @Override
        public int read(char[] chars, int offset, int length) throws IOException {
            int count = super.read(chars, offset, length);
            if (failing && count == -1) {
                throw new IOException("device error");
            }
            return count;
        }

        @Override
        public void close() throws IOException {
            closed = true;
            super.close();
        }
    }
}
