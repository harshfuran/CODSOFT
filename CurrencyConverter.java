import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.Scanner;

public class CurrencyConverter {

    static HashMap<String, String> symbols = new HashMap<>();

    static {
        symbols.put("USD", "$");
        symbols.put("INR", "₹");
        symbols.put("EUR", "€");
        symbols.put("GBP", "£");
        symbols.put("JPY", "¥");
    }

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter base currency (USD, INR, EUR): ");
        String base = sc.next().toUpperCase();

        System.out.print("Enter target currency: ");
        String target = sc.next().toUpperCase();

        System.out.print("Enter amount: ");
        double amount = sc.nextDouble();

        try {
            // New working API
            String apiUrl = "https://open.er-api.com/v6/latest/" + base;

            URL url = new URL(apiUrl);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            BufferedReader br = new BufferedReader(
                    new InputStreamReader(conn.getInputStream())
            );

            StringBuilder response = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                response.append(line);
            }
            br.close();

            String json = response.toString();

            // Extract target currency rate
            int index = json.indexOf("\"" + target + "\":");
            if (index == -1) {
                throw new RuntimeException("Currency not found");
            }

            int start = index + target.length() + 3;
            int end = json.indexOf(",", start);
            double rate = Double.parseDouble(json.substring(start, end));

            double converted = amount * rate;
            String symbol = symbols.getOrDefault(target, "");

            System.out.println("\nConverted Amount:");
            System.out.println(symbol + " " + converted + " " + target);

        } catch (Exception e) {
            System.out.println("Failed to fetch exchange rate.");
            System.out.println("Reason: " + e.getMessage());
        }

        sc.close();
    }
}
