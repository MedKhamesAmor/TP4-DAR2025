import java.net.InetSocketAddress;

public class ClientHandler {
    private InetSocketAddress address;
    private String username;

    public ClientHandler(InetSocketAddress address, String username) {
        this.address = address;
        this.username = username;
    }

    public InetSocketAddress getAddress() {
        return address;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        ClientHandler that = (ClientHandler) obj;
        return address.equals(that.address);
    }

    @Override
    public int hashCode() {
        return address.hashCode();
    }
}