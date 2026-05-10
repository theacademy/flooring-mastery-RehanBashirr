package com.wileyedge.flooringmastery.dao;

import com.wileyedge.flooringmastery.dto.Order;

import java.io.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/*
// "implements OrderDao" means this class MUST include all methods defined in the OrderDao interface
 */
public class OrderDaoFileImpl implements OrderDao {

    // Folder containing order files
    private final String ORDERS_FOLDER = "src/main/resources/Orders/";

    // Single-file export (required user story; not the optional stretch format)
    private final String EXPORT_FILE =
            "src/main/resources/Export/AllOrdersExport.txt";

    // Example: 1,John,Ohio,Tile,100.00
    private final String DELIMITER = ",";

    // Date format used in order file names
    private final DateTimeFormatter FILE_FORMAT =
            DateTimeFormatter.ofPattern("MMddyyyy");

    // Stores orders in memory
    private final Map<LocalDate, Map<Integer, Order>> orders =
            new HashMap<>();

    // Gets all orders for a specific date
    @Override
    public Map<Integer, Order> getOrdersByDate(LocalDate date)
            throws FlooringPersistenceException {

        loadOrders(date);

        return orders.getOrDefault(date, new HashMap<>());
    }

    // Adds a new order
    @Override
    public Order addOrder(LocalDate date, Order order)
            throws FlooringPersistenceException {
        return upsertOrder(date, order); // (upsert = add or update) to store the order
    }

    // Edits an existing order
    @Override
    public Order editOrder(LocalDate date, Order order)
            throws FlooringPersistenceException {
        return upsertOrder(date, order); // Uses the same upsert logic to update the order details
    }

    // Removes an order
    @Override
    public Order removeOrder(LocalDate date, int orderNumber)
            throws FlooringPersistenceException {

        loadOrders(date);  // Load orders for the given date from file into memory

        Order removed = orders.get(date).remove(orderNumber); // Remove the specific order using its order number

        writeOrders(date); // Save updated order data back to the file after removal

        return removed;
    }

    // Gets a single order for a specific date and order number
    @Override
    public Order getOrder(LocalDate date, int orderNumber)
            throws FlooringPersistenceException {

        loadOrders(date); // Load all orders for the given date from file into memory

        Map<Integer, Order> dailyOrders = orders.get(date); // Get all orders for that specific date

        if (dailyOrders == null) { // If no orders exist for that date, return null
            return null;
        }

        return dailyOrders.get(orderNumber);  // Return the specific order using its order number
    }

    // Finds the next available order number
    @Override
    public int getNextOrderNumber(LocalDate date)
            throws FlooringPersistenceException {

        int max = 0;

        for (String fileName : getOrderFileNames()) { // Loop through all order file names in the folder

            if (fileName.startsWith("Orders_")) { // Only process files that are order files (ignore other files in the folder)

                // Convert the file name into a LocalDate (extracts the date from the file name)
                // Example: Orders_05102026.txt → 2026-05-10
                LocalDate fileDate =
                        parseDateFromOrderFileName(fileName);

                loadOrders(fileDate);

                Map<Integer, Order> fileOrders =  // Get all orders for that file/date
                        orders.get(fileDate);

                if (fileOrders != null) { // If orders exist for that file

                    int fileMax = fileOrders.keySet() // Find the highest order number in that file
                            .stream()
                            .mapToInt(Integer::intValue)
                            .max()
                            .orElse(0);  // If there are no orders in the file, default to 0

                    max = Math.max(max, fileMax);  // Update max if this file has a higher order number
                }
            }
        }

        return max + 1; // Return the next available order number
    }

    // Exports all order rows into one file (same columns as daily order files)
    @Override
    public void exportAllData()
            throws FlooringPersistenceException {

        File exportPath = new File(EXPORT_FILE);
        File parent = exportPath.getParentFile();
        if (parent != null) {
            parent.mkdirs();
        }

        try (PrintWriter out = new PrintWriter(
                new FileWriter(exportPath))) {

            out.println("OrderNumber,CustomerName,State,TaxRate," +
                    "ProductType,Area,CostPerSquareFoot," +
                    "LaborCostPerSquareFoot,MaterialCost," +
                    "LaborCost,Tax,Total");

            for (String fileName : getOrderFileNames()) {

                if (fileName.startsWith("Orders_")) {

                    try (BufferedReader br = new BufferedReader(
                            new FileReader(ORDERS_FOLDER + fileName))) {

                        br.readLine();

                        String line;

                        while ((line = br.readLine()) != null) {
                            if (!line.isBlank()) {
                                out.println(line);
                            }
                        }
                    }
                }
            }

        } catch (IOException e) {

            throw new FlooringPersistenceException(
                    "Could not export data.", e);
        }
    }

    // Loads orders from a file into memory
    private void loadOrders(LocalDate date)
            throws FlooringPersistenceException {

        // Skip loading if already loaded
        if (orders.containsKey(date)) {
            return;
        }

        Map<Integer, Order> dailyOrders = new HashMap<>();

        // Build the file name using the date (e.g., Orders_05102026.txt)
        String fileName = ORDERS_FOLDER
                + "Orders_"
                + date.format(FILE_FORMAT)
                + ".txt";

        File file = new File(fileName);

        // Create empty map if file does not exist
        if (!file.exists()) {
            orders.put(date, dailyOrders);
            return;
        }

        try (BufferedReader br = new BufferedReader(
                new FileReader(fileName))) {

            // Skip header row (column names)
            br.readLine();

            String currentLine;

            while ((currentLine = br.readLine()) != null) {

                String[] tokens = splitLine(currentLine);

                Order order = new Order();

                // Fill order fields using data from file
                order.setOrderNumber(
                        Integer.parseInt(tokens[0]));

                order.setCustomerName(tokens[1]);
                order.setState(tokens[2]);
                order.setTaxRate(new BigDecimal(tokens[3]));
                order.setProductType(tokens[4]);
                order.setArea(new BigDecimal(tokens[5]));

                order.setCostPerSquareFoot(
                        new BigDecimal(tokens[6]));

                order.setLaborCostPerSquareFoot(
                        new BigDecimal(tokens[7]));

                order.setMaterialCost(
                        new BigDecimal(tokens[8]));

                order.setLaborCost(
                        new BigDecimal(tokens[9]));

                order.setTax(new BigDecimal(tokens[10]));

                order.setTotal(new BigDecimal(tokens[11]));

                dailyOrders.put(order.getOrderNumber(), order);
            }

            orders.put(date, dailyOrders);

        } catch (IOException e) {
            // Throw custom exception if file reading fails
            throw new FlooringPersistenceException(
                    "Could not load orders.", e);
        }
    }

    // Writes all orders for a specific date back into a file
    private void writeOrders(LocalDate date)
            throws FlooringPersistenceException {

        // Ensure the Orders folder exists
        new File(ORDERS_FOLDER).mkdirs();

        // Build file name for this date
        String fileName = ORDERS_FOLDER
                + "Orders_"
                + date.format(FILE_FORMAT)
                + ".txt";

        try (PrintWriter out = new PrintWriter(
                new FileWriter(fileName))) {

            // Header row
            out.println("OrderNumber,CustomerName,State,TaxRate," +
                    "ProductType,Area,CostPerSquareFoot," +
                    "LaborCostPerSquareFoot,MaterialCost," +
                    "LaborCost,Tax,Total");

            // Write each order
            for (Order order : orders.get(date).values()) {

                out.println(order.getOrderNumber() + DELIMITER
                        + "\"" + order.getCustomerName() + "\""
                        + DELIMITER
                        + order.getState() + DELIMITER
                        + order.getTaxRate() + DELIMITER
                        + order.getProductType() + DELIMITER
                        + order.getArea() + DELIMITER
                        + order.getCostPerSquareFoot() + DELIMITER
                        + order.getLaborCostPerSquareFoot() + DELIMITER
                        + order.getMaterialCost() + DELIMITER
                        + order.getLaborCost() + DELIMITER
                        + order.getTax() + DELIMITER
                        + order.getTotal());
            }

        } catch (IOException e) {

            throw new FlooringPersistenceException(
                    "Could not save order data.", e);
        }
    }

    // Splits CSV lines while handling quoted commas
    private String[] splitLine(String line) {

        List<String> tokens = new ArrayList<>();

        boolean inQuotes = false;

        StringBuilder current = new StringBuilder();

        for (char c : line.toCharArray()) {

            if (c == '"') {

                inQuotes = !inQuotes;

            } else if (c == ',' && !inQuotes) {

                tokens.add(current.toString());

                current = new StringBuilder();

            } else {

                current.append(c);
            }
        }

        tokens.add(current.toString());

        return tokens.toArray(new String[0]);
    }

    // Gets all order file names
    private Set<String> getOrderFileNames() {

        File dir = new File(ORDERS_FOLDER);

        if (!dir.exists() || !dir.isDirectory()) {
            return Set.of();
        }

        return Stream.of(Objects.requireNonNull(dir.listFiles()))
                .filter(file -> !file.isDirectory())
                .map(File::getName)
                .collect(Collectors.toSet());
    }

    // Converts file name into LocalDate
    private LocalDate parseDateFromOrderFileName(String fileName) {

        String dateStr = fileName
                .replace("Orders_", "")
                .replace(".txt", "");

        return LocalDate.parse(dateStr, FILE_FORMAT);
    }

    // Shared method for add/edit logic
    private Order upsertOrder(LocalDate date, Order order)
            throws FlooringPersistenceException {

        loadOrders(date);

        orders.computeIfAbsent(date, k -> new HashMap<>())
                .put(order.getOrderNumber(), order);

        writeOrders(date);

        return order;
    }
}