package studio.heavyblock.forky.version;

import org.galemc.gale.version.AbstractPaperVersionFetcher;

public class ForkyVersionFetcher extends AbstractPaperVersionFetcher {

    public static final String DOWNLOAD_PAGE = "https://www.heavyblock.studio";

    public ForkyVersionFetcher() {
        super(
            DOWNLOAD_PAGE,
            "HeavyBlock Studio",
            "Forky",
            "heavyblock",
            "Forky",
            ApiType.GITHUB
        );
    }
}
