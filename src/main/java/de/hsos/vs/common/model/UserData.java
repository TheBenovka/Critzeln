package de.hsos.vs.common.model;

public class UserData {
    private String name;
    private String token;
    private boolean isValid;
    private long closingTimestamp;
    public UserData(String name, String token, boolean isValid, long timestamp) {
        this.name = name;
        this.token = token;
        this.isValid = isValid;
        this.closingTimestamp = timestamp;
    }

    public String getName() {
        return name;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public boolean isValid() {
        return isValid;
    }

    public void setValid(boolean valid) {
        isValid = valid;
    }

    public long getClosingTimestamp() {
        return closingTimestamp;
    }

    public void setClosingTimestamp(long closingTimestamp) {
        this.closingTimestamp = closingTimestamp;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        UserData userData = (UserData) o;

        if (!name.equals(userData.name)) return false;
        return token.equals(userData.token);
    }
}
