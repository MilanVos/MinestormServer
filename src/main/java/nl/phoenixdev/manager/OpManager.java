package nl.phoenixdev.manager;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class OpManager {

    private static final Set<String> ops = Collections.synchronizedSet(new HashSet<>());

    public static void addOp(String username) {
        ops.add(username.toLowerCase());
    }

    public static void removeOp(String username) {
        ops.remove(username.toLowerCase());
    }

    public static boolean isOp(String username) {
        return ops.contains(username.toLowerCase());
    }

    public static Set<String> getOps() {
        return Collections.unmodifiableSet(ops);
    }
}
