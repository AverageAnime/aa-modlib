package dev.averageanime.lib.config;

import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.UnaryOperator;

/**
 * Carries a config file written before a registry name changed onto the new name. Without it the stored
 * line keeps registering the old id and the new one never appears, since registration reads the file the
 * player already has rather than the shipped defaults.
 */
public final class EntryRenames {

    private static final char CLAUSE = '@';

    private EntryRenames() {}

    /**
     * Swaps the name at the front of each line that {@code renames} lists, keeping its tuning fields and
     * {@code @} clauses verbatim. A renamed line whose new name the list already holds is dropped rather
     * than registered twice. Run it ahead of {@link RegistryCondition#inherit}, so the new name is the one
     * that picks up a default's clauses.
     *
     * @param renames old name to new name
     * @param idOf reads an entry's name out of a line with its {@code @} clause already removed
     * @return {@code entries} itself when nothing was renamed
     */
    public static List<String> apply(List<String> entries, Map<String, String> renames,
                                     UnaryOperator<String> idOf, Logger logger) {
        if (renames.isEmpty()) return entries;

        Set<String> present = new HashSet<>();
        for (String entry : entries) present.add(idOf.apply(payload(entry)));

        List<String> result = new ArrayList<>(entries.size());
        List<String> renamed = new ArrayList<>();
        for (String entry : entries) {
            String id = idOf.apply(payload(entry));
            String target = renames.get(id);
            if (target == null) {
                result.add(entry);
                continue;
            }
            renamed.add(id + " -> " + target);
            if (present.add(target)) result.add(target + entry.substring(id.length()));
        }
        if (renamed.isEmpty()) return entries;

        // A warning, and named: the file on disk still says the old name, and this is the only place the
        // player is told which lines to update.
        logger.warn("Config entries naming a renamed registry id were carried over to the new name: {}. "
                + "Update these lines to stop this warning.", String.join(", ", renamed));
        return List.copyOf(result);
    }

    private static String payload(String entry) {
        int at = entry.indexOf(CLAUSE);
        return at < 0 ? entry : entry.substring(0, at);
    }
}
