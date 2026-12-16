package lan.debugcartel.lib.proc;

import java.util.UUID;

public record ProcEvent(UUID uuid, long sequenceID, String text) {
    
}
