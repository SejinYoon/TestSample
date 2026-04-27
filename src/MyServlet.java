import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.eclipse.jetty.client.HttpClient;
import com.google.gson.Gson;
import java.io.IOException;
import java.util.Map;

public class MyServlet extends HttpServlet {
    private final HttpClient httpClient;
    private final Gson gson;
    private final ModelConfig config;

    public MyServlet(HttpClient httpClient, Gson gson, ModelConfig config) {
        this.httpClient = httpClient;
        this.gson = gson;
        this.config = config;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getRequestURI();

        if ("/status".equals(path)) {
            sendJsonResponse(resp, 200, Map.of("status", "UP", "jetty_client_running", httpClient.isRunning()));
        } else if ("/models".equals(path)) {
            sendJsonResponse(resp, 200, config);
        } else {
            sendJsonResponse(resp, 404, Map.of("error", "Not Found", "path", path));
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getRequestURI();

        if ("/inference".equals(path)) {
            new Thread(new ThreadWorker(req, resp, httpClient, gson, config)).start();
        } else {
            sendJsonResponse(resp, 404, Map.of("error", "Not Found", "path", path));
        }
    }

    private void sendJsonResponse(HttpServletResponse resp, int status, Object body) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        resp.setStatus(status);
        resp.getWriter().println(gson.toJson(body));
    }
}
