package persistence;

import com.abhi.inventory.model.Product;
import com.abhi.inventory.model.ProductStatus;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class ProductRepository {
    private final Path path;

    public ProductRepository(Path path) throws IOException {

        if(path == null){
            throw new IllegalArgumentException(
                    "Path cannot be null"
            );
        }

        if (Files.exists(path) && !Files.isRegularFile(path)) {
            throw new IllegalArgumentException(
                    "Path must point to a regular file."
            );
        }

        if(path.getParent() != null){
            Files.createDirectories(path.getParent());
        }

        if (!Files.exists(path)){
                Files.createFile(path);
        }

        this.path = path;
    }

    public void saveProducts(Map<String, Product> products) throws IOException {
        StringBuilder builder = new StringBuilder();
        for(Product item : products.values()){

            builder.append(item.getId())
                    .append(",").append(item.getStatus())
                    .append(",").append(escapeCSV(item.getName()))
                    .append(",").append(escapeCSV(item.getDesc()))
                    .append(",").append(escapeCSV(item.getCategory()))
                    .append(",").append(item.getPrice())
                    .append(",").append(item.getQuantity())
                    .append(",").append(item.getQtyThreshold())
                    .append("\n");
        }

        Files.writeString(path, builder.toString());
    }

    private String escapeCSV(String value){
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    public Map<String, Product> loadProducts() throws IOException{
        Map<String, Product> products = new HashMap<>();
        Product product;
        ArrayList<String> components = new ArrayList<>();
        StringBuilder builder = new StringBuilder();
        boolean insideQuotes = false;

        for(String string : Files.readAllLines(path)){
            for (int i = 0; i < string.length(); i++) {

                char current = string.charAt(i);

                if (current == '"') {
                    if (insideQuotes
                            && i + 1 < string.length()
                            && string.charAt(i + 1) == '"') {

                        builder.append('"');
                        i++;

                    } else {
                        insideQuotes = !insideQuotes;
                    }

                } else if (current == ',' && !insideQuotes) {
                    components.add(builder.toString());
                    builder.setLength(0);

                } else {
                    builder.append(current);
                }
            }
            components.add(builder.toString());
            builder.setLength(0);

            if (insideQuotes || components.size() != 8) {
                throw new IOException("Invalid product record.");
            }

            product = new Product(
                    components.get(0),
                    components.get(2),
                    components.get(3),
                    components.get(4),
                    Double.parseDouble(components.get(5)),
                    Integer.parseInt(components.get(6)),
                    Integer.parseInt(components.get(7))
            );

            ProductStatus status = ProductStatus.valueOf(components.get(1));
            if(status == ProductStatus.INACTIVE){
                product.toggleStatus();
            }
            products.put(product.getId(), product);
            components.clear();
        }

        return products;
    }
}
