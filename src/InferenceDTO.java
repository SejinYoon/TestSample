import com.google.gson.annotations.SerializedName;
import java.util.List;

/** 클라이언트 요청 객체 */
class InferenceRequest {
    @SerializedName("modelname") public String modelName;
    public List<String> queries;
}

/** 클라이언트 응답 객체 */
class InferenceResponse {
    public List<String> results;
    public InferenceResponse(List<String> results) { this.results = results; }
}
