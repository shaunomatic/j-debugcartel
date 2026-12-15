package lan.debugcartel.lib.proc;

import java.io.File;
import java.util.UUID;

public record ProcResult(UUID uuid, int exitCode, String description, String startTime, String finishTime, File outFile) {
    
}
