import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.spec.PKCS8EncodedKeySpec;
import java.time.Instant;
import java.util.Base64;
import java.util.Set;
public class LocalJwt {
    private static final Path DIR=Path.of("keys");
    public static void main(String[] args) throws Exception {
        if(args.length==1 && args[0].equals("init")) { init(); return; }
        if(args.length!=1 || !Set.of("ADMIN","READER").contains(args[0])) throw new IllegalArgumentException("Use init, ADMIN or READER");
        long now=Instant.now().getEpochSecond();
        String claims="{\"iss\":\"https://employee.local\",\"aud\":\"employee-api\",\"sub\":\"local-"+args[0]+"\",\"upn\":\"local-"+args[0]+"\",\"groups\":[\""+args[0]+"\"],\"iat\":"+now+",\"exp\":"+(now+3600)+"}";
        String unsigned=encode("{\"alg\":\"RS256\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8))+"."+encode(claims.getBytes(StandardCharsets.UTF_8));
        String pem=Files.readString(DIR.resolve("private.pem")).replaceAll("-----[^-]+-----|\\s", "");
        PrivateKey key=KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(Base64.getDecoder().decode(pem)));
        Signature signer=Signature.getInstance("SHA256withRSA"); signer.initSign(key); signer.update(unsigned.getBytes(StandardCharsets.US_ASCII));
        System.out.println(unsigned+"."+encode(signer.sign()));
    }
    private static void init() throws Exception {
        Files.createDirectories(DIR);
        if(Files.exists(DIR.resolve("private.pem")) || Files.exists(DIR.resolve("public.pem"))) throw new IllegalStateException("Keys already exist; refusing overwrite");
        KeyPairGenerator generator=KeyPairGenerator.getInstance("RSA"); generator.initialize(2048); KeyPair pair=generator.generateKeyPair();
        write("private.pem","PRIVATE KEY",pair.getPrivate().getEncoded()); write("public.pem","PUBLIC KEY",pair.getPublic().getEncoded());
        try { Files.setPosixFilePermissions(DIR.resolve("private.pem"),java.nio.file.attribute.PosixFilePermissions.fromString("rw-------")); } catch(UnsupportedOperationException ignored) {}
        System.out.println("Local keys created. Do not commit private.pem.");
    }
    private static void write(String file,String label,byte[] data) throws Exception {
        Files.writeString(DIR.resolve(file),"-----BEGIN "+label+"-----\n"+Base64.getMimeEncoder(64,new byte[]{10}).encodeToString(data)+"\n-----END "+label+"-----\n",StandardOpenOption.CREATE_NEW);
    }
    private static String encode(byte[] data) { return Base64.getUrlEncoder().withoutPadding().encodeToString(data); }
}
