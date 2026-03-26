package data;

public enum Terrain {
	GRASS(1),
	MOUNTAIN(30),
	WATER(Integer.MAX_VALUE);
	
	private final int cost;
	
	Terrain(int cost){
		this.cost = cost;
	}
	public int getCost() {
		return cost;
	}
}
