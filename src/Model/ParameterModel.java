package Model;

import Symbol.SymbolNode;

public class ParameterModel implements SymbolNode {
    String parameterName;
    String parameterType;
    String methodId;

    private String parameterId;



    public String getParameterId() {
        if (this.parameterId != null && !this.parameterId.isEmpty()) {
            return this.parameterId;
        }


        String baseMethod = (this.methodId == null || this.methodId.isEmpty()) ? "" : this.methodId.trim() + ":";
        String cleanParamName = (this.parameterName == null || this.parameterName.isEmpty()) ? "unknownParam" : this.parameterName.trim();

        this.parameterId = baseMethod + cleanParamName;
        return this.parameterId;
    }

    @Override
    public String getId(){
        return getParameterId();
    }


    public void setMethodId(String methodId) {
        this.methodId = methodId;
    }

    public String getParameterName() {
        return parameterName;
    }

    public String getParameterType() {
        return parameterType;
    }

    public void setParameterName(String parameterName) {
        this.parameterName = parameterName;
    }

    public void setParameterType(String parameterType) {
        this.parameterType = parameterType;
    }
}
