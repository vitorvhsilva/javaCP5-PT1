import java.math.BigInteger;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;

public class RSA {
    public final BigInteger p;
    public final BigInteger q;
    public final BigInteger n;
    public final BigInteger phi;
    public final BigInteger e;
    public final BigInteger d;
    private final SecureRandom rnd = new SecureRandom();

    public RSA() {
        this.p = new BigInteger("41");
        this.q = new BigInteger("53");
        this.e = new BigInteger("3");
        this.n = p.multiply(q);
        this.phi = p.subtract(BigInteger.ONE).multiply(q.subtract(BigInteger.ONE));
        this.d = e.modInverse(phi);
    }

    public RSA(BigInteger p, BigInteger q, BigInteger eOverride) {
        this.p = p;
        this.q = q;
        this.e = eOverride;
        this.n = p.multiply(q);
        this.phi = p.subtract(BigInteger.ONE).multiply(q.subtract(BigInteger.ONE));
        this.d = e.modInverse(phi);
    }

    public String encryptString(String plain, BigInteger remoteE, BigInteger remoteN) {
        byte[] bytes = plain.getBytes();
        int maxBlockSize = (remoteN.bitLength() - 1) / 8;
        List<String> chunks = new ArrayList<>();
        for (int i = 0; i < bytes.length; i += maxBlockSize) {
            int len = Math.min(maxBlockSize, bytes.length - i);
            byte[] part = new byte[len];
            System.arraycopy(bytes, i, part, 0, len);
            BigInteger m = new BigInteger(1, part);
            BigInteger c = m.modPow(remoteE, remoteN);
            chunks.add(c.toString());
        }
        return String.join(",", chunks);
    }

    public String decryptString(String encryptedChunks) {
        if (encryptedChunks == null || encryptedChunks.trim().isEmpty()) return "";
        String[] parts = encryptedChunks.split(",");
        ArrayList<Byte> out = new ArrayList<>();
        for (String s : parts) {
            BigInteger c = new BigInteger(s);
            BigInteger m = c.modPow(d, n);
            byte[] bytes = m.toByteArray();
            if (bytes.length > 1 && bytes[0] == 0) {
                byte[] tmp = new byte[bytes.length - 1];
                System.arraycopy(bytes, 1, tmp, 0, tmp.length);
                bytes = tmp;
            }
            for (byte b : bytes) out.add(b);
        }
        byte[] arr = new byte[out.size()];
        for (int i = 0; i < out.size(); i++) arr[i] = out.get(i);
        return new String(arr);
    }

    public BigInteger getN() { return n; }
    public BigInteger getE() { return e; }
    public BigInteger getD() { return d; }

    @Override
    public String toString() {
        return String.format("""
                --- CHAVES RSA ---
                p = %s
                q = %s
                n = %s
                φ(n) = %s
                e = %s
                d = %s
                -------------------
                """, p, q, n, phi, e, d);
    }
}
