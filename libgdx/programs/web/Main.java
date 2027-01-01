package web;

import com.badlogic.gdx.utils.StreamUtils;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.*;

/** Asks the web server of the test, whose address is the first argument. */
public class Main {
    static String server;

    static void say(Object value) {
        System.out.println(value);
    }

    static void address(String text) {
        try {
            URL url = new URL(text);
            say(url + " " + url.getProtocol() + " " + url.getHost() + " " + url.getPort() + " "
                + url.getDefaultPort() + " " + url.getPath() + " " + url.getQuery() + " " + url.getFile()
                + " " + url.getRef() + " " + url.getUserInfo() + " " + url.getAuthority());
        } catch (MalformedURLException error) {
            say(error.getMessage() + " " + error.getClass().getSimpleName());
        }
    }

    static String read(InputStream in) throws IOException {
        return StreamUtils.copyStreamToString(in);
    }

    static HttpURLConnection open(String path) throws IOException {
        return (HttpURLConnection) new URL(server + path).openConnection();
    }

    static void addresses() throws Exception {
        for (String text : new String[] {"http://libgdx.com", "https://me:pw@Example.com:8443/a/b.png?x=1&y=2#part",
                 "nothing", "gopher://x/y", "file:/tmp/a.txt", "http://[::1]:80/x", " http://a.b/c "})
            address(text);
        URL base = new URL(server + "/dir/page?q");
        say(new URL(base, "other.png") + " " + new URL(base, "/root") + " " + new URL(base, "http://x.y/z") + " "
            + new URL("http", "h", 90, "/f") + " " + new URL("http", "h", "/f?a") + " "
            + new URI(server + "/uri").toURL());
        say(base.equals(new URL(server + "/dir/page?q")) + " " + base.equals(new URL(server + "/dir/page")) + " "
            + base.sameFile(new URL(server + "/dir/page?q#r")) + " " + base.toExternalForm());
    }

    static void settings() throws Exception {
        HttpURLConnection c = open("/hello?name=x");
        c.setDoInput(true);
        c.setDoOutput(false);
        c.setUseCaches(true);
        c.setConnectTimeout(3000);
        c.setReadTimeout(3000);
        c.setRequestProperty("X-Mine", "one");
        c.setRequestProperty("x-mine", "two");
        say(c.getRequestMethod() + " " + c.getDoInput() + " " + c.getConnectTimeout() + " "
            + c.getRequestProperty("X-Mine") + " " + c.getInstanceFollowRedirects() + " "
            + HttpURLConnection.getFollowRedirects());
        c.connect();
        try {
            c.setDoInput(true);
        } catch (IllegalStateException error) {
            say(error.getMessage());
        }
        say(c.getResponseCode() + " " + c.getResponseMessage() + " "
            + (c.getResponseCode() == HttpURLConnection.HTTP_OK) + " " + c.getContentType() + " "
            + c.getContentLength() + " " + c.getHeaderField("x-answer") + " " + c.getHeaderField("none") + " "
            + c.getHeaderFieldInt("X-Number", 3) + " " + c.getHeaderFieldInt("no", 3) + " "
            + c.getHeaderFields().get("X-Answer"));
        say(read(c.getInputStream()));
        c.disconnect();
        try {
            c.setRequestProperty("a", "b");
        } catch (IllegalStateException error) {
            say(error.getMessage());
        }
    }

    static void bodies() throws Exception {
        HttpURLConnection c = open("/post");
        c.setRequestMethod("POST");
        c.setDoOutput(true);
        c.setRequestProperty("Content-Type", "text/plain");
        OutputStream out = c.getOutputStream();
        out.write("some ".getBytes());
        out.write('b');
        out.write("xodyx".getBytes(), 1, 3);
        out.close();
        say(c.getResponseCode() + " " + read(c.getInputStream()));
        c = open("/post");
        c.setDoOutput(true);
        c.getOutputStream().write(66);
        say(c.getResponseCode() + " " + read(c.getInputStream()) + " " + c.getRequestMethod());
        InputStream in = new URL(server + "/bytes").openStream();
        byte[] bytes = new byte[300];
        int count = 0;
        for (int n; (n = in.read(bytes, count, bytes.length - count)) > 0;)
            count += n;
        say(count + " " + bytes[200] + " " + bytes[255]);
        URLConnection plain = new URL(server + "/hello").openConnection();
        say(plain.getContentLength() + " " + (plain instanceof HttpURLConnection) + " " + plain);
    }

    static void redirects() throws Exception {
        HttpURLConnection c = open("/go");
        say(c.getResponseCode() + " " + read(c.getInputStream()) + " " + c.getURL() + " " + c.getURL().getQuery());
        c = open("/go");
        c.setInstanceFollowRedirects(false);
        say(c.getResponseCode() + " " + c.getHeaderField("Location"));
    }

    static void failures() throws Exception {
        HttpURLConnection c = open("/missing");
        try {
            c.getInputStream();
        } catch (FileNotFoundException error) {
            say("missing " + error.getMessage());
        }
        say(c.getResponseCode() + " " + c.getResponseMessage() + " " + read(c.getErrorStream()));
        try {
            open("/broken").getInputStream();
        } catch (IOException error) {
            say(error.getMessage());
        }
        try {
            new URL("http://127.0.0.1:1/x").openConnection().getInputStream();
        } catch (ConnectException error) {
            say("refused");
        }
        try {
            open("/hello").setRequestMethod("FETCH");
        } catch (ProtocolException error) {
            say(error.getMessage());
        }
        try {
            open("/hello").getOutputStream();
        } catch (ProtocolException error) {
            say(error.getMessage());
        }
    }

    public static void main(String[] args) throws Exception {
        server = args[0];
        addresses();
        settings();
        bodies();
        redirects();
        failures();
    }
}
