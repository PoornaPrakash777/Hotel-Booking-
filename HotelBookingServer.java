import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.util.ArrayList;

public class HotelBookingServer {

    static class Booking {
        String name, room, date;
        Booking(String n, String r, String d) {
            name = n; room = r; date = d;
        }
    }

    static ArrayList<Booking> bookings = new ArrayList<>();

    public static void main(String[] args) throws Exception {

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        // API to store a new booking
        server.createContext("/book", new HttpHandler() {
            @Override
            public void handle(HttpExchange ex) throws IOException {
                String query = ex.getRequestURI().getQuery();
                String[] parts = query.split("&");

                String name = parts[0].split("=")[1];
                String room = parts[1].split("=")[1];
                String date = parts[2].split("=")[1];

                bookings.add(new Booking(name, room, date));

                String response = "Booking confirmed for " + name;
                ex.sendResponseHeaders(200, response.length());
                OutputStream os = ex.getResponseBody();
                os.write(response.getBytes());
                os.close();
            }
        });

        // API to view all bookings
        server.createContext("/view", new HttpHandler() {
            @Override
            public void handle(HttpExchange ex) throws IOException {
                StringBuilder sb = new StringBuilder();
                sb.append("<h2>All Bookings</h2>");
                sb.append("<ul>");
                for (Booking b : bookings) {
                    sb.append("<li>")
                      .append(b.name).append(" - Room ").append(b.room)
                      .append(" on ").append(b.date)
                      .append("</li>");
                }
                sb.append("</ul>");

                String response = sb.toString();
                ex.sendResponseHeaders(200, response.length());
                OutputStream os = ex.getResponseBody();
                os.write(response.getBytes());
                os.close();
            }
        });

        System.out.println("Server started at http://localhost:8080");
        server.start();
    }
}
