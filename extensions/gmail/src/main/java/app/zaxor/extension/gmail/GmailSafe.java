// extensions/gmail/src/main/java/app/zaxor/extension/gmail/GmailSafe.java
// Portions derived from bearinmindcat/morphe-patches (GPL-3.0): org.ungoogled.gmail.Safe

package app.zaxor.extension.gmail;

@SuppressWarnings("unused")
public final class GmailSafe {

    private GmailSafe() {
    }

    /**
     * Guards MenuInflater shortcut charAt(0) against empty string caused by XML round-tripping
     * of the Delete backspace shortcut character when strings.xml is decoded/rebuilt.
     */
    public static char charAt(String s, int index) {
        return s != null && index >= 0 && index < s.length() ? s.charAt(index) : (char) 0;
    }
}
