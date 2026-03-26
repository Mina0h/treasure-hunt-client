package data;

public class Tile {
	private Terrain terrain;
	
	private boolean hasPlayer = false;
	private boolean hasEnemy = false;
	
	private boolean hasMyFort = false;
	private boolean hasEnemyFort = false;
	private boolean hasTreasure = false;
	
	private boolean isTreasureDiscovered = false;
	private boolean isTreasureCollected = false;
	
	private boolean isFortCandidate = false;
	
	private boolean isFortDiscovered = false;
	
	public Tile(Terrain terrain) {
		this.terrain = terrain;
	}

	public Terrain getTerrain() {
		return terrain;
	}
	
	public boolean hasPlayer() {
		return hasPlayer;
	}
	
	public void setPlayer(boolean bool) {
		this.hasPlayer = bool;
	}
	
	public boolean hasEnemy() {
		return hasEnemy;
	}
	
	public void setEnemy(boolean bool) {
		this.hasEnemy = bool;
	}
	
	public boolean hasMyFort() {
		return hasMyFort;
	}
	
	public void setMyFort(boolean bool) {
		this.hasMyFort = bool;
	}
	
	public boolean hasEnemyFort() {
		return hasEnemyFort;
	}
	
	public void setEnemyhFort(boolean bool) {
		this.hasEnemyFort = bool;
	}
	
	public boolean isTreasureDiscovered() {
        return isTreasureDiscovered;
    }

    public void setTreasureDiscovered(boolean bool) {
        this.isTreasureDiscovered = bool;
    }

    public boolean isEnemyFortDiscovered() {
    	return isFortDiscovered;
    }
    
    public void setEnemyFortDiscovered(boolean bool) {
    	this.isFortDiscovered = bool;
    }
    
    public boolean hasTreasure() {
		return hasTreasure;
	}
	
	public void setTreasure(boolean bool) {
		this.hasTreasure = bool;
	}
	
    public boolean isTreasureCollected() {
        return isTreasureCollected;
    }

    public void setTreasureCollected(boolean bool) {
        this.isTreasureCollected = bool;
    }
    
    public boolean isFortCandidate() {
    	return this.isFortCandidate;
    }
    
    public void setFortCandidate(boolean bool) {
    	this.isFortCandidate = bool;
    }
}
