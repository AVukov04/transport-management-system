package org.example.service;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;
import org.example.dto.TransportFileDto;
import org.example.entity.Transport;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.math.BigDecimal;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AccessDeniedException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

public class TransportFileService {

    private static final String[] COLUMNS = {"id", "departureLocation", "destination", "departureDate",
            "arrivalDate", "price", "transportType", "cargoWeight", "passengerCount", "cargoDescription", "paid",
            "company", "client", "driver", "vehicle"};

    // without it Excel does not recognise UTF-8 and shows Cyrillic text wrongly
    private static final char BOM = '\uFEFF';

    // Excel runs a cell that starts with one of these as a formula
    private static final String FORMULA_START = "=+-@\t\r";

    // the header is read from the first line of the file
    private static final CSVFormat READ_FORMAT = CSVFormat.DEFAULT.builder()
            .setHeader()
            .setSkipHeaderRecord(true)
            // an empty column name is rejected by our header check, with our message
            .setAllowMissingColumnNames(true)
            .get();

    public static int exportTransports(Path path) {
        checkNotFolder(path);
        // read before opening the file, so a failed query does not leave it empty
        List<Transport> transports = TransportService.getTransports().stream()
                .sorted(Comparator.comparing(Transport::getId))
                .toList();
        Writer writer;
        try {
            writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8);
        } catch (NoSuchFileException e) {
            throw new IllegalArgumentException("The folder " + path.toAbsolutePath().getParent() + " does not exist!");
        } catch (AccessDeniedException e) {
            throw new IllegalArgumentException("No permission to write " + path.toAbsolutePath() + "!");
        } catch (IOException e) {
            throw writeError(e);
        }
        writeTransports(transports, writer);
        return transports.size();
    }

    // closes the writer, also when something fails
    static void writeTransports(List<Transport> transports, Writer target) {
        try (Writer writer = target;
             CSVPrinter printer = new CSVPrinter(writer, CSVFormat.DEFAULT)) {
            writer.write(BOM);
            printer.printRecord((Object[]) COLUMNS);
            for (Transport t : transports) {
                printer.printRecord(
                        t.getId(),
                        asText(t.getDepartureLocation()),
                        asText(t.getDestination()),
                        t.getDepartureDate(),
                        t.getArrivalDate(),
                        t.getPrice().toPlainString(),
                        t.getTransportType(),
                        t.getCargoWeight() == null ? null : BigDecimal.valueOf(t.getCargoWeight()).toPlainString(),
                        t.getPassengerCount(),
                        asText(t.getCargoDescription()),
                        t.isPaid(),
                        asText(t.getCompany().getName()),
                        asText(t.getClient().getFirstName() + " " + t.getClient().getLastName()),
                        asText(t.getDriver().getFirstName() + " " + t.getDriver().getLastName()),
                        asText(t.getVehicle().getRegistrationNumber()));
            }
        } catch (IOException e) {
            throw writeError(e);
        }
    }

    public static List<TransportFileDto> readTransports(Path path) {
        checkNotFolder(path);
        BufferedReader reader;
        try {
            reader = Files.newBufferedReader(path, StandardCharsets.UTF_8);
        } catch (NoSuchFileException e) {
            throw new IllegalArgumentException("The file " + path.toAbsolutePath() + " does not exist!");
        } catch (AccessDeniedException e) {
            throw new IllegalArgumentException("No permission to read " + path.toAbsolutePath() + "!");
        } catch (IOException e) {
            throw readError(e);
        }
        return readTransports(reader);
    }

    // closes the reader, also when something fails
    static List<TransportFileDto> readTransports(BufferedReader source) {
        try (BufferedReader reader = source;
             CSVParser parser = READ_FORMAT.parse(skipBom(reader))) {
            List<String> header = parser.getHeaderNames();
            if (header.size() == 1 && header.getFirst().contains(";")) {
                throw new IllegalArgumentException("The values in the file are separated with ; instead of commas!");
            }
            // the columns are read by name, so their order does not matter;
            // the size check catches a column given twice, which the set hides
            if (header.size() != COLUMNS.length || !Set.copyOf(header).equals(Set.of(COLUMNS))) {
                throw new IllegalArgumentException("The file is not a transports file!");
            }
            List<TransportFileDto> result = new ArrayList<>();
            for (CSVRecord row : parser) {
                if (!row.isConsistent()) {
                    throw new IllegalArgumentException("Invalid file format in row " + row.getRecordNumber() + "!");
                }
                result.add(new TransportFileDto(row.get("id"), fromText(row.get("departureLocation")),
                        fromText(row.get("destination")), row.get("departureDate"), row.get("arrivalDate"),
                        row.get("price"), row.get("transportType"), row.get("cargoWeight"),
                        row.get("passengerCount"), fromText(row.get("cargoDescription")), row.get("paid"),
                        fromText(row.get("company")), fromText(row.get("client")), fromText(row.get("driver")),
                        fromText(row.get("vehicle"))));
            }
            return result;
        } catch (UncheckedIOException e) {
            // the parser wraps errors that happen while it goes through the rows
            throw readError(e.getCause());
        } catch (IOException e) {
            throw readError(e);
        }
    }

    // a wrong file is the user's mistake, other IO errors are not
    private static RuntimeException readError(IOException e) {
        if (e instanceof CharacterCodingException) {
            return new IllegalArgumentException("The file is not saved in UTF-8 encoding!");
        }
        return new UncheckedIOException("The file could not be read: " + e.getMessage(), e);
    }

    private static UncheckedIOException writeError(IOException e) {
        return new UncheckedIOException("The file could not be written: " + e.getMessage(), e);
    }

    // a leading ' makes Excel show the value as text; a value that already starts with ' gets one too,
    // so that reading removes exactly the one added here
    private static String asText(String value) {
        if (value != null && !value.isEmpty()
                && (FORMULA_START.indexOf(value.charAt(0)) >= 0 || value.charAt(0) == '\'')) {
            return "'" + value;
        }
        return value;
    }

    private static String fromText(String value) {
        return value.startsWith("'") ? value.substring(1) : value;
    }

    // checked before opening, because on Linux a folder can be opened for reading
    private static void checkNotFolder(Path path) {
        if (Files.isDirectory(path)) {
            throw new IllegalArgumentException(path.toAbsolutePath() + " is a folder, not a file!");
        }
    }

    private static Reader skipBom(BufferedReader reader) throws IOException {
        reader.mark(1);
        if (reader.read() != BOM) {
            reader.reset();
        }
        return reader;
    }
}
