package edu.connectx;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

final class PasswordHash {
    private static final int ITERATIONS=160_000;
    private PasswordHash() { }
    static String create(String password) throws Exception {
        byte[] salt=new byte[16]; new SecureRandom().nextBytes(salt);
        return ITERATIONS+":"+Base64.getEncoder().encodeToString(salt)+":"+Base64.getEncoder().encodeToString(derive(password,salt,ITERATIONS));
    }
    static boolean verify(String password,String stored) throws Exception {
        String[] p=stored.split(":"); if(p.length!=3)return false; int n=Integer.parseInt(p[0]); byte[] salt=Base64.getDecoder().decode(p[1]); byte[] expected=Base64.getDecoder().decode(p[2]);
        return MessageDigest.isEqual(expected,derive(password,salt,n));
    }
    private static byte[] derive(String password,byte[] salt,int n)throws Exception { PBEKeySpec spec=new PBEKeySpec(password.toCharArray(),salt,n,256); try{return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();}finally{spec.clearPassword();} }
}
