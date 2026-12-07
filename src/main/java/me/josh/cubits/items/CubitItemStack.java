package me.josh.cubits.items;

import me.josh.cubits.Main;
import me.josh.cubits.cubitdata.CubitDatabase;

import java.io.*;
import java.util.logging.Logger;

public class CubitItemStack implements Serializable {

    private static final long serialVersionUID = 3;
    private transient ItemBase itemBase;
    private  int amount;

    /*
     * SAVE SAFETY: if a saved stack points at an item identifier that no longer
     * exists (renamed or removed item), we keep the raw identifier here and write
     * it back out unchanged on the next save. Previously the stack was zeroed and
     * dropped, which permanently deleted the player's items.
     *
     * transient = not part of the default field data, so the save layout is
     * exactly the same as before (identifier is still written with writeUTF).
     */
    private transient String unresolvedIdentifier;

    public CubitItemStack(ItemBase itemBase, int amount){
        this.itemBase = itemBase;
        this.amount = amount;
    }

    // Serialization Methods
    @Serial
    private void readObject(ObjectInputStream in)
            throws IOException, ClassNotFoundException {
        in.defaultReadObject();

        String identifier = in.readUTF();
        itemBase = CubitDatabase.getAllItem(identifier);
        unresolvedIdentifier = null;

        if (itemBase == null && identifier != null && !identifier.isBlank()) {
            unresolvedIdentifier = identifier;

            logger().warning(
                    "Saved item '" + identifier + "' is not a known item. Keeping it in the save "
                            + "untouched (amount " + amount + ") so it comes back if the item is re-added."
            );
        }
    }

    @Serial
    private void writeObject(ObjectOutputStream out) throws IOException {
        out.defaultWriteObject();

        String identifier;

        if (itemBase != null) {
            identifier = itemBase.getIdentifier();
        } else if (unresolvedIdentifier != null) {
            identifier = unresolvedIdentifier;
        } else {
            identifier = "";
        }

        out.writeUTF(identifier == null ? "" : identifier);
    }

    private static Logger logger() {
        Main main = Main.getInstance();
        return main != null ? main.getLogger() : Logger.getLogger("Cubits");
    }

    /**
     * True when this stack came from the save file but its item no longer exists.
     * Such stacks are kept aside by {@link me.josh.cubits.playerdata.CubitPlayerInventory}
     * so the rest of the plugin never sees a stack with a null item.
     */
    public boolean isUnresolved() {
        return itemBase == null && unresolvedIdentifier != null && !unresolvedIdentifier.isBlank();
    }

    public String getUnresolvedIdentifier() {
        return unresolvedIdentifier;
    }

    public ItemBase getItemBase() {
        return itemBase;
    }

    public void setItemBase(ItemBase itemBase) {
        this.itemBase = itemBase;

        if (itemBase != null) {
            unresolvedIdentifier = null;
        }
    }

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }
}
