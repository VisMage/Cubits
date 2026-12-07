package me.josh.cubits.lootbox;

import me.josh.cubits.playerdata.MiniGameToken;
import me.josh.cubits.playerdata.PlayerProfile;

import java.util.Locale;

public class TokenLootboxEntry implements LootboxEntry {
    private final MiniGameToken token;
    private final int amount;

    public TokenLootboxEntry(MiniGameToken token, int amount) {
        this.token = token;
        this.amount = amount;
    }

    @Override
    public void obtain(PlayerProfile profile) {
        if (profile == null || token == null || amount <= 0) {
            return;
        }

        profile.addMiniGameTokens(token, amount);
    }

    @Override
    public String getRewardName() {
        if (token == null) {
            return amount + " Tokens";
        }

        return amount + " " + formatEnumName(token.name());
    }

    public MiniGameToken getToken() {
        return token;
    }

    public int getAmount() {
        return amount;
    }

    private String formatEnumName(String enumName) {
        if (enumName == null || enumName.isBlank()) {
            return "";
        }

        String[] words = enumName.toLowerCase(Locale.ROOT).split("_");
        StringBuilder formattedName = new StringBuilder();

        for (String word : words) {
            if (word.isBlank()) {
                continue;
            }

            if (!formattedName.isEmpty()) {
                formattedName.append(" ");
            }

            formattedName
                    .append(Character.toUpperCase(word.charAt(0)))
                    .append(word.substring(1));
        }

        return formattedName.toString();
    }
}