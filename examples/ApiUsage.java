import com.floodguard.api.FloodGuardApi;
import org.bukkit.Bukkit;

public final class ApiUsage {
    public FloodGuardApi api() {
        return Bukkit.getServicesManager().load(FloodGuardApi.class);
    }
}
