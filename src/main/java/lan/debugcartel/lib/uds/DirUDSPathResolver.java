package lan.debugcartel.lib.uds;

import java.nio.file.Path;

public class DirUDSPathResolver implements UDSPathResolver {

    private final String _dirPath;

    public DirUDSPathResolver(String directoryPath) {
        _dirPath = directoryPath;
    }

    @Override
    public Path getUDSFilePath(final String serverName) {
        return Path.of(_dirPath).resolve(serverName + ".socket");
    }
    
}
