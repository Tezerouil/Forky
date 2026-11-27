package studio.heavyblock.forky.version;

import org.galemc.gale.version.AbstractPaperVersionFetcher;

public class ForkyVersionFetcher extends AbstractPaperVersionFetcher {

    public static final String DOWNLOAD_PAGE = "https://discord.gg/cZ92tUYyFp";

    public ForkyVersionFetcher() {
        super(
            DOWNLOAD_PAGE,
            "Tezerouil",
            "Forky",
            "Tezerouil",
            "Forky",
            ApiType.GITHUB
        );
    }
}
