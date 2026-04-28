import com.google.gson.reflect.TypeToken;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.server.ServerConnector;
import org.eclipse.jetty.servlet.ServletContextHandler;
import org.eclipse.jetty.servlet.ServletHandler;
import org.eclipse.jetty.servlet.ServletHolder;
import org.eclipse.jetty.client.HttpClient;
import com.google.gson.Gson;

import javax.servlet.Servlet;
import java.io.FileReader;
import java.util.List;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        try {
            Gson gson = new Gson();
            ModelConfig config;
            try (FileReader reader = new FileReader("MODELS.JSON")) {
                config = gson.fromJson(reader, ModelConfig.class);
            }
            //Map으로 저장하고싶을떄
            // Map<String, List<String>> models = gson.fromJson(modelsStr, new TypeToken<Map<String, List<String>>>() {}.getType());
            //객체로 저장하고 싶을때
            // ClientRequest req = gson.fromJson(req.getContent(), ClientRequest.class);
            //List > 배열 : String[] numArr = numList.toArray(new int[0]);
            //배열 > List : List<Integer> scoreList = new ArrayList<>(Arrays.asList(scores));

            // Jetty 9 HttpClient 설정
            HttpClient httpClient = new HttpClient();
            httpClient.start();

            // 1. Jetty 9 서버 생성 (8080 포트)
            Server server = new Server();
            ServerConnector connector = new ServerConnector(server);
            connector.setHost("127.0.0.1");
            connector.setPort(8080);
            server.addConnector(connector);

            // 2. 컨텍스트 설정
            ServletHandler handler = new ServletHandler();
            MyServlet myServlet = new MyServlet(httpClient, gson, config);
            handler.addServletWithMapping(new ServletHolder(myServlet), "/*");
            server.setHandler(handler);
            server.start();

            System.out.println("Jetty 9 Server started on port 8080");
            server.join();

        } catch (Exception e) {
            System.err.println("Critical startup error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
