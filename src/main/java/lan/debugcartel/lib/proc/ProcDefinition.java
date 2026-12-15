package lan.debugcartel.lib.proc;

import java.io.File;
import java.util.Map;

public record ProcDefinition(File workingDir, Map<String, String> env, 
                                boolean isCleanEnv, String[] command, long timeoutSeconds) {
    public static long SIX_HOUR_SECONDS = 21600L; 
}
