import com.google.gson.annotations.SerializedName;
import java.util.List;

public class ModelConfig {
    public List<ModelInfo> models;

    public static class ModelInfo {
        @SerializedName("modelname") public String modelName;
        public List<ClassMapping> classes;
        public String url;
    }

    public static class ClassMapping {
        public String code;
        public String value;
    }
}
