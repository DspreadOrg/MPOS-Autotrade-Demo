package co.dspread.demoui.utils;

public class FiveByteCounter {
    private byte[] counter = new byte[5];

    public FiveByteCounter(long initialValue) {
        setCounterValue(initialValue);
    }

    public void setCounterValue(long value) {
        for (int i = 4; i >= 0; i--) {
            counter[i] = (byte) value;
            value >>>= 8;
        }
    }

    public void increment() {
        int carry = 1;
        for (int i = 4; i >= 0; i--) {
            int sum = (counter[i] & 0xFF) + carry;
            counter[i] = (byte) sum;
            carry = sum >>> 8;
        }
    }

    public byte[] getValue() {
        return counter;
    }

    public static void main(String[] args) {
        FiveByteCounter counter = new FiveByteCounter(3030323200L);

        for (int i = 0; i < 10; i++) {
            System.out.println("Counter value: " + counter.getValue());
            counter.increment();
        }
    }
}
