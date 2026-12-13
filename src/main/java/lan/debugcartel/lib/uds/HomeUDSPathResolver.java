package lan.debugcartel.lib.uds;

import java.nio.file.Path;

public class HomeUDSPathResolver implements UDSPathResolver {

    @Override
    public Path getUDSFilePath(final String serverName) {
        return Path.of(System.getProperty("user.home")).resolve(serverName + ".socket");
    }
    
}
