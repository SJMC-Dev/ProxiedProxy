package work.art1st.proxiedproxy.platform.common.connection;

import net.kyori.adventure.text.Component;
import work.art1st.proxiedproxy.PPlugin;

import java.net.InetSocketAddress;
import java.util.Locale;

public interface PLoginInboundConnection {
    void sendLoginPluginMessage(String message);
    boolean isDirectConnection();
    /** Should only affect the effect of functions like "getRemoteAddress", not the address of the actual connection. */
    void setRemoteAddress(String remoteAddress);
    void disconnect(Component reason);
    default boolean isVHostFromClient(String address, String vHostValue) {
        String cleanedAddress = cleanAddress(address);
        String origAddress = vHostValue.toLowerCase(Locale.ROOT);
        PPlugin.debugOutput("ENTRY checker: origAddress = " + origAddress + " cleanedAddress = " + cleanedAddress);
        /* ENTRY would not append fml* at the end. It must be from the client if the address ends with fml*. */
        if (origAddress.endsWith("\0fml\0")
                || origAddress.endsWith("\0fml2\0")
                || origAddress.endsWith("\0fml3\0")
                || origAddress.endsWith("\0fml4\0")
                || origAddress.endsWith("forge")) {
            return true;
        }
        if (origAddress.indexOf('\0') > -1) {
            return false;
        }
        return cleanedAddress.equals(cleanAddress(origAddress));
    }

    private static String cleanAddress(String address) {
        String cleaned = address.toLowerCase(Locale.ROOT);
        int queryIdx = cleaned.indexOf('?');
        if (queryIdx > -1) {
            cleaned = cleaned.substring(0, queryIdx);
        }
        while (!cleaned.isEmpty() && cleaned.charAt(cleaned.length() - 1) == '.') {
            cleaned = cleaned.substring(0, cleaned.length() - 1);
        }
        return cleaned;
    }
}
