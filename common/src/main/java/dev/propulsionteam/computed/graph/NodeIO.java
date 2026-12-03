package dev.propulsionteam.computed.graph;

public final class NodeIO {
    private final Object[] inputs;
    private final Object[] fields;
    private final Object[] outputs;

    NodeIO(Object[] inputs, Object[] fields, Object[] outputs) {
        this.inputs = inputs;
        this.fields = fields;
        this.outputs = outputs;
    }

    public double number(int input) {
        return (Double) inputs[input];
    }

    public boolean bool(int input) {
        return (Boolean) inputs[input];
    }

    public String text(int input) {
        return (String) inputs[input];
    }

    public void set(int output, double value) {
        outputs[output] = value;
    }

    public void set(int output, boolean value) {
        outputs[output] = value;
    }

    public void set(int output, String value) {
        outputs[output] = value;
    }

    void passField(int field, int output) {
        outputs[output] = fields[field];
    }
}
