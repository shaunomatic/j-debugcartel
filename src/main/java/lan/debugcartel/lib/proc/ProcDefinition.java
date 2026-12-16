package lan.debugcartel.lib.proc;

import java.io.File;
import java.util.Map;

public record ProcDefinition(File workingDir, Map<String, String> env, 
                                boolean isCleanEnv, String[] command) {
}
