package lan.debugcartel.lib.uds;

import java.nio.file.Path;

/**
 * UDSPathResolver
 * 
 * Provides a path to the Unix Domain Socket file.
 * This CANNOT be a remote filesystem.
 */
public interface UDSPathResolver {
    Path getUDSFilePath(String serverName);
}
