import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.eclipse.jetty.client.HttpClient;
import org.eclipse.jetty.client.api.ContentResponse;
import org.eclipse.jetty.client.util.StringContentProvider; // Jetty 9 방식
import com.google.gson.Gson;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ThreadWorker implements Runnable {
    private final HttpServletRequest req;
    private final HttpServletResponse resp;
    private final HttpClient httpClient;
    private final Gson gson;
    private final ModelConfig config;

    public ThreadWorker(HttpServletRequest req, HttpServletResponse resp, HttpClient httpClient, Gson gson, ModelConfig config) {
        this.req = req;
        this.resp = resp;
        this.httpClient = httpClient;
        this.gson = gson;
        this.config = config;
    }

    @Override
    public void run() {
        try {
            StringBuilder sb = new StringBuilder();
            try (BufferedReader reader = req.getReader()) {
                String line;
                while ((line = reader.readLine()) != null) sb.append(line);
            }
            InferenceRequest clientReq = gson.fromJson(sb.toString(), InferenceRequest.class);

            if (clientReq == null || clientReq.queries == null) {
                sendResponse(400, new ErrorRes("Invalid request body"));
                return;
            }

            ModelConfig.ModelInfo targetModel = null;
            if (config != null && config.models != null) {
                targetModel = config.models.stream()
                        .filter(m -> m.modelName.equals(clientReq.modelName))
                        .findFirst().orElse(null);
            }

            if (targetModel == null) {
                sendResponse(404, new ErrorRes("Model not found"));
                return;
            }

            List<String> results = new ArrayList<>();
            for (String query : clientReq.queries) {
                String code = callAI(targetModel.url, query.trim());
                results.add(convertToValue(targetModel, code));
            }

            sendResponse(200, new InferenceResponse(results));

        } catch (Exception e) {
            System.err.println("Worker Error: " + e.getMessage());
            try { sendResponse(500, new ErrorRes(e.getMessage())); } catch (IOException ignored) {}
        }
    }

    private String callAI(String url, String query) throws Exception {
        String json = gson.toJson(new AIRequest(query));
        // Jetty 9.4 HttpClient API 적용
        ContentResponse res = httpClient.POST(url)
                .content(new StringContentProvider(json, "UTF-8"), "application/json")
                .send();
        return gson.fromJson(res.getContentAsString(), AIResponse.class).result;
    }

    private String convertToValue(ModelConfig.ModelInfo model, String code) {
        //   *filter(c -> c.code.equals(code)): 전달받은 코드와 일치하는 설정을 찾습니다.
        //   * map(c -> c.value): 찾은 설정에서 우리가 원하는 '값(텍스트)'만 꺼냅니다.
        //   * orElse("unknown"): 만약 MODELS.JSON에 정의되지 않은 이상한 코드가 들어오면 "unknown"이라고 표시하여 에러를 방지합니다.
        return model.classes.stream()
                .filter(c -> c.code.equals(code)).map(c -> c.value).findFirst().orElse("unknown");
    }

    private void sendResponse(int status, Object body) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        resp.setStatus(status);
        resp.getWriter().println(gson.toJson(body));
    }

    static class ErrorRes { String error; ErrorRes(String e) { this.error = e; } }
}
