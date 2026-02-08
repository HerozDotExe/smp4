package dev.hrz0.smp4.States;

import java.util.HashMap;
import java.util.UUID;

public class UsernameCache extends HashMap<String, String> {
    public String getPlayerUsername(UUID uuid) {
        return get(uuid.toString());
    }

    public void cachePlayerUsername(UUID uuid, String username) {
        put(uuid.toString(), username);
    }
}
