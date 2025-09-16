package MapGame;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Scanner;



public class MapGame
{
	public static int maxX = 10;
	public static int maxY = 10;
	public static int maxItems = 25;
	public static int maxPlayers = 25;
	
	public static String mapFile = "MapStory.csv";
	public static String playerFile = "player.csv";
	public static String itemFile = "item.csv";
	public static String winFile = "win.csv";
	
	public static int itemCount = 0;
	public static int playerCount = 0;
	
	public static mapBlock[][] map = new mapBlock[maxX][maxY];
	public static Player p = new Player();  //the main player
	public static Item[] items = new Item[maxItems];
	public static Player[] npcs = new Player[maxPlayers];
	
	public static boolean playing = true;
	public static Scanner s = new Scanner(System.in);
	
	public static void main(String[] args)
	{

		initialize();

		int[] npcsHere = new int[maxPlayers];
		
		System.out.println("Welcome to My Game");
		
		while(playing)
		{
			showMap();

			moveNpcs();
			npcsHere = showNpcs();
			if (npcsHere[0] > 0)
			{
				combat(npcsHere);
			}
			move(npcsHere);
			checkForWin();
				
		}
		if (p.isAlive())
		{
			System.out.println("Welcome home, weary (BUT RICH) traveller.\nThe Game is your domain.");
		}
		else 
		{
			System.out.println("YOU FAILED... Try Again...");
		}
	}
	
	private static boolean checkForWin()
	{
		boolean win = false;
		if(p.isAlive())
		{
			int winX = 5;
			int winY = 6;
			if (p.xpos == winX && p.ypos == winY);
		}
		else
		{
			playing = false;
			win = false;
		}
		
		return win;
	}

	private static void combat(int[] npcsHere)
	{
		
		for(int i = 1; i <= npcsHere[0]; i++)
		{
			if(npcs[npcsHere[i]].combative > 0)
			{
				int npcRoll = rollForInitiative();
				int playerRoll = rollForInitiative();
				
				if (npcRoll > playerRoll)
				{
					//fight
					int hit = rollForHit();
					if (hit > (p.armor + armorTotal(p.items,p.itemCount)))
					{
						int damage = rollForDamage();
						damage += damageTotal(npcs[npcsHere[i]].items,npcs[npcsHere[i]].itemCount) + p.strength;
						p.health = p.health - damage; 
						System.out.println(npcs[npcsHere[i]].title  + " hits with " + damage + " damage.  Your health now at " + p.health);
						if (!p.isAlive())
						{
							playing = false;
						}
					} else
					{
						System.out.println(" A swing and a miss...  " + npcs[npcsHere[i]].title + " failed in his attack");
					}
				}
			}
		}
	}
	
	private static void attack(int[] npcsHere)
	{
		
		for(int i = 1; i <= npcsHere[0]; i++)
		{
			if(npcs[npcsHere[i]].combative > 0)
			{
				
					int hit = rollForHit();
					System.out.println("You Roll..." + hit);
					if (hit > (npcs[npcsHere[i]].armor + armorTotal(npcs[npcsHere[i]].items,npcs[npcsHere[i]].itemCount)))
					{
						int damage = rollForDamage();
						damage += damageTotal(p.items,p.itemCount) + p.strength;
						npcs[npcsHere[i]].health = npcs[npcsHere[i]].health - damage; 
						System.out.println(p.title  + " hits " + npcs[npcsHere[i]].title + " with " + damage + " damage.  Health now at " + npcs[npcsHere[i]].health);
						if (!npcs[npcsHere[i]].isAlive())
						{
							//drop stuff
							drop(npcs[npcsHere[i]]);
							npcs[npcsHere[i]].title = "The body of " + npcs[npcsHere[i]].title;
						}
						
					} else
					{
						System.out.println(" WHOOSH...  " + p.title + " failed but made a good breeze with that swing");
					}
			}
		}
	}


	private static int damageTotal(int[] items2, int itemCount2)
	{
		int total = 0;
		for (int i = 0; i < itemCount2; i++)
		{
			total += items[items2[i]].damage;
		}
		
		return total;
	}

	
	private static int armorTotal(int[] items2, int itemCount2)
	{
		int total = 0;
		for (int i = 0; i < itemCount2; i++)
		{
			total += items[items2[i]].armor;
		}
		System.out.println("Obeject Armor = " + total);
		return total;
	}

	private static int rollForDamage()
	{
		int roll =  getRand(1,6);
		return roll;
	}	
	
	private static int rollForHit()
	{
		int roll =  getRand(1,20);
		return roll;
	}

	
	private static int rollForInitiative()
	{
		int roll = getRand(1,20);
		return roll;
	
	}

	private static void moveNpcs()
	{
		for(int i = 1; i <= playerCount; i++)
		{
			if(p.moveable == 1)
			{
				//move this guy
				switch (getRand(1,4))
				{
				case 1:  //go north
				//	System.out.println(npcs[i].title + " attempts to go north");
					if (wall(map[npcs[i].xpos][npcs[i].ypos],'n'))
					{
					//	System.out.println("There is a wall to the north\n");
					} 
					else 
					{
						npcs[i].ypos -= 1;
					}
					break;
				case 2:  //go south
					//System.out.println(npcs[i].title + " attempts to go south");
					if (wall(map[npcs[i].xpos][npcs[i].ypos],'s'))
					{
					//	System.out.println("There is a wall to the south\n");
					} 
					else 
					{
						npcs[i].ypos += 1;
					}					
					break;
				case 3:  //go east
					//System.out.println(npcs[i].title + " attempts to go east");
					if (wall(map[npcs[i].xpos][npcs[i].ypos],'e'))
					{
						//System.out.println("There is a wall to the east\n");
					} 
					else 
					{
						npcs[i].xpos += 1;
					}					
					break;
				case 4:  //go west
					//System.out.println(npcs[i].title + " attempts to go west");
					if (wall(map[npcs[i].xpos][npcs[i].ypos],'w'))
					{
						//System.out.println("There is a wall to the west\n");
					} 
					else 
					{
						npcs[i].xpos -= 1;
					}						
					break;
				default:
					System.out.println("I shouldn't be here...");
					break;
				}
			}
		}
	}
	
	public static int getRand(int min, int max)
	{
		if (min >= max)
		{
			System.out.println("Range Error: min greater than max");
			return -1;
		}
		
		int r = (int)(Math.random() * ((max - min) + 1)) + min;    //.32445768764468876545
		return r;
	}		

	private static int[] showNpcs()
	{
		int[] people = new int[maxPlayers];
		int pcount = 0;
		
		for(int i = 1; i <= playerCount; i++)
		{
			if((npcs[i].xpos == p.xpos) && (npcs[i].ypos == p.ypos))
			{
				System.out.println(npcs[i].title + " is here.");
				pcount++;
				people[pcount] = i;
			}
		}
		people[0] = pcount;
		return people;
	}

	public static void showMap()
	{
		System.out.println("\n" + map[p.xpos][p.ypos].title + "\n" + map[p.xpos][p.ypos].desc);
		//x,y for map block, 
		for(int idx = 0; idx < map[p.xpos][p.ypos].itemCount; idx++)
		{
			int itemIdx = map[p.xpos][p.ypos].itemsHere[idx];
			System.out.printf("There is a/an %s here\n",items[itemIdx].title);
		}
	}
	
	public static boolean wall(mapBlock m, char direction)
	{
		switch(direction)
		{
		case 'n':
			if (m.n == 1)
				return true;
			
			break;
		case 's':
			if (m.s == 1)
				return true;
			
			break;
		case 'e':
			if (m.e == 1)
				return true;
			
			break;
		case 'w':
			if (m.w == 1)
				return true;
			
			break;			
		}
			
		return false;
	}
	
	public static int find(String itemName)
	{
		int index = 0;
		
		for (int i = 1; i <= itemCount; i ++)
		{
			if(itemName.equalsIgnoreCase(items[i].title))
			{
				index = i;
			}
		}
		
		return index;
	}

	public static int findByIndex(int idx, Player source) //find in player item list
	{
		int i = 0;
		boolean found = false;
		
		
		while (!found && (i < source.itemCount))
		{
			if (source.items[i] != idx)
			{
				i++;
			}
			else
			{
				found = true;
				return i;
			}
		}
		if (!found)
		{
			return -1;
		}

		return i;
	}	
	
	public static int findByIndex(int idx) //find in player item list
	{
		int i = 0;
		boolean found = false;
		
		
		while (!found && (i < p.itemCount))
		{
			if (p.items[i] != idx)
			{
				i++;
			}
			else
			{
				found = true;
				return i;
			}
		}
		if (!found)
		{
			return -1;
		}

		return i;
	}
	
	public static int findByIndex(int idx, int xpos, int ypos)  //find in map location
	{
		int i = 0;
		boolean found = false;
		
		
		while (!found && (i < map[xpos][ypos].itemCount))
		{
			if (map[xpos][ypos].itemsHere[i] != idx)
			{
				i++;
			}
			else
			{
				found = true;
				return i;
			}
		}
		if (!found)
		{
			return -1;
		}

		return i;
	}

	public static void remove(int idx)  //from player inventory
	{
		int mapStuffIdx = findByIndex(idx);
		
		if (mapStuffIdx >= 0)
		{
			p.items[mapStuffIdx] = p.items[p.itemCount -1];
			p.items[p.itemCount -1] = 0;
			p.itemCount--;
		}
		
	}	
	
	public static void remove(int idx, Player source)  //from player inventory
	{
		int mapStuffIdx = findByIndex(idx,source);
		
		if (mapStuffIdx >= 0)
		{
			source.items[mapStuffIdx] = source.items[source.itemCount -1];
			source.items[source.itemCount -1] = 0;
			source.itemCount--;
		}
		
	}
	
	public static void remove(int idx, int xpos, int ypos)  //from map block
	{
		int mapStuffIdx = findByIndex(idx,xpos,ypos);
		
		if (mapStuffIdx >= 0)
		{
			map[xpos][ypos].itemsHere[mapStuffIdx] = map[xpos][ypos].itemsHere[map[xpos][ypos].itemCount -1];
			map[xpos][ypos].itemsHere[map[xpos][ypos].itemCount -1] = 0;
			map[xpos][ypos].itemCount--;
		}
		
	}
	
	public static void drop (Player source, String[] data)
	{
		if (source.itemCount == 0)
		{
			System.out.println("Nothing to Drop. Doesn't that backpack feel light?");
		} 
		else
		{
			String stuff = data[1];
			
			//finds that it is a legal item
			int itemIdx = find(stuff);  
			
			//verify in inventory
			int itemCheck = findByIndex(itemIdx);
			
			if ((itemCheck >= 0) && (itemIdx > 0))
			{
				map[p.xpos][p.ypos].itemsHere[map[p.xpos][p.ypos].itemCount++] = itemIdx;
				System.out.println(source.title + " drops the " + stuff + ".");
				remove(itemIdx, source);
				
			}
			else
			{
				System.out.println("Um...  There is no " + stuff + " here.");
			}
		}
	}
	
	public static void drop (Player source)
	{
		for(int i = 0; i<source.itemCount;i++)
		{
			int itemIdx = source.items[i];
			
			map[p.xpos][p.ypos].itemsHere[map[p.xpos][p.ypos].itemCount++] = itemIdx;
			System.out.println(source.title + " drops the " + items[source.items[i]].title + ".");
			remove(itemIdx, source);
		}
	}
	
	public static int drop (Player source, int itemCount)
	{
		int itemIdx = 0;
		for(int i = 0; i < source.itemCount; i++)
		{
			itemIdx = source.items[i];		
		
			//map[p.xpos][p.ypos].itemsHere[map[p.xpos][p.ypos].itemCount++] = itemIdx;
				//System.out.println(source.title + " drops the " + stuff + ".");
				remove(itemIdx, source);

		}
			return itemIdx;
			
	}
		
	public static void move(int[] npcsHere)
	{
		if(p.isAlive())
		{
		
			String command = "";
			System.out.print("<N S E W> ");
			String line = s.nextLine();
			
			String[] data;
			data = line.split(" ",2);
			command = data[0];
			
			switch (command)
			{
				case "attack":
				case "Attack":
				case "a":
				case "A":
					attack(npcsHere);
					
					break;
					
				case "Steal":
				case "steal":
					steal(npcsHere);
					
					break;	
				case "inventory":
				case "Inventory":
				case "i":
				case "I":
					System.out.println("You are carrying:");
					for (int a = 0; a < p.itemCount; a++)
					{
						System.out.println(items[p.items[a]].title);
					}
					
					break;
				case "help":
				case "Help":
				case "H":
				case "h":
					menu();
					
					break;
				case "Get":
				case "get":
				case "g":
				case "G":
					if (map[p.xpos][p.ypos].itemCount == 0)
					{
						System.out.println("Nothing to Get. Look closer. Do you need glasses?");
					} 
					else
					{
						String stuff = data[1];
						
						//finds that it is a legal item
						int itemIdx = find(stuff);  
						
						//verify on map
						int itemCheck = findByIndex(itemIdx,p.xpos,p.ypos);
						
						if ((itemCheck >= 0) && (itemIdx > 0))
						{
							p.items[p.itemCount++] = itemIdx;
							System.out.println("You pick up the " + stuff + ".");
							remove(itemIdx, p.xpos, p.ypos);  // start here
							
						}
						else
						{
							System.out.println("Um...  There is no " + stuff + " here.");
						}
					}
					break;
			
				case "Drop":
				case "drop":
				case "d":
				case "D":
					drop(p, data);
					
					break;
			
				case "N":
				case "n":
					if (wall(map[p.xpos][p.ypos],'n'))
					{
						System.out.println("There is a wall to the north\n");
					} 
					else 
					{
						p.ypos -= 1;
					}
					break;
				case "S":
				case "s":
					if (wall(map[p.xpos][p.ypos],'s'))
					{
						System.out.println("There is a wall to the south\n");
					} 
					else 
					{
						p.ypos += 1;
					}				
					break;
				case "E":
				case "e":
					if (wall(map[p.xpos][p.ypos],'e'))
					{
						System.out.println("There is a wall to the east\n");
					} 
					else 
					{
						p.xpos += 1;
					}				
					break;		
				case "W":
				case "w":
					if (wall(map[p.xpos][p.ypos],'w'))
					{
						System.out.println("There is a wall to the west\n");
					} 
					else 
					{
						p.xpos -= 1;
					}				
					break;
				default:
					break;	
			}
		}
	}
	
	private static int pickup(int itemIdx)
	{
		p.items[p.itemCount++] = itemIdx;
		return itemIdx;
	}
	
	private static void menu()
	{
		System.out.println("\nCommands:\n***************");
		System.out.println("A - Attack");
		System.out.println("Steal - To Steal");
		System.out.println("I - Inventory");
		System.out.println("G - Get (item name)");
		System.out.println("D - Drop (item name)");
		System.out.println("N - North");
		System.out.println("E - East");
		System.out.println("S - South");
		System.out.println("W - West");
	}
	
	private static void steal(int[] npcsHere)
	{
		int victim = 1;
		if (npcsHere[0] > 0)
		{
			victim = getRand(1,npcsHere[0]);
		}
		int roll = rollForIntelligence();
		if(roll> npcs[npcsHere[victim]].intelligence);
		{
			System.out.println("Stealing from " + npcs[npcsHere[victim]].title);
			if (npcs[npcsHere[victim]].itemCount > 0)
			{
				int itemIdx = pickup(drop(npcs[npcsHere[victim]],npcs[npcsHere[victim]].itemCount));
				System.out.println("You stole a " + items[itemIdx].title);
			}
			else
			{
				System.out.println(npcs[npcsHere[victim]].title + " has nothing to steal");
			}
		}
		
	}
	
	private static int rollForIntelligence() {
		return 0;
	}

	public static void initialize()
	{
		String cfile = "";
		try 
		{
			//Map File
			cfile = mapFile;
			FileReader fr = new FileReader(mapFile);
			BufferedReader br = new BufferedReader(fr);
			
			String splitBy = ",";
			String line = br.readLine();
			
			while(line != null)
			{
				String[] data = line.split(splitBy);
				
				int xpos = Integer.parseInt(data[0]);
				int ypos = Integer.parseInt(data[1]);
				
				String t = data[2];
				String d = data[3];
				
				int n = Integer.parseInt(data[4]);
				int s = Integer.parseInt(data[5]);
				int e = Integer.parseInt(data[6]);
				int w = Integer.parseInt(data[7]);
				
				//System.out.println("Adding map block " + xpos + "," + ypos + " - " +t );
				
				map[xpos][ypos] = new mapBlock(t,d,n,s,e,w);
				
				
				line = br.readLine();
			}
			
			br.close();

			//Player File
			cfile = playerFile;
			fr = new FileReader(playerFile);
			br = new BufferedReader(fr);
			
			splitBy = ",";
			line = br.readLine();

				String[] data = line.split(splitBy);
				
				p.xpos = Integer.parseInt(data[0]);
				p.ypos = Integer.parseInt(data[1]);
				
				p.title = data[2];
				p.desc = data[3];
				//skip [4], [5]
				p.health = Integer.parseInt(data[6]);
				p.armor = Integer.parseInt(data[7]);	
				p.strength = Integer.parseInt(data[8]);
				p.dexterity = Integer.parseInt(data[9]);
				p.intelligence = Integer.parseInt(data[10]);

				line = br.readLine();
				
				while(line != null)  //npcs numbered 1-24 (maxPlayers -1)
				{
					playerCount++;
					npcs[playerCount] = new Player();
					
					data = line.split(splitBy);
					
					npcs[playerCount].xpos = Integer.parseInt(data[0]);
					npcs[playerCount].ypos = Integer.parseInt(data[1]);
					
					npcs[playerCount].title = data[2];
					npcs[playerCount].desc = data[3];
					npcs[playerCount].moveable = Integer.parseInt(data[4]);
					npcs[playerCount].combative = Integer.parseInt(data[5]);
					npcs[playerCount].health = Integer.parseInt(data[6]);
					npcs[playerCount].armor = Integer.parseInt(data[7]);	
					npcs[playerCount].strength = Integer.parseInt(data[8]);
					npcs[playerCount].dexterity = Integer.parseInt(data[9]);
					npcs[playerCount].intelligence = Integer.parseInt(data[10]);
					
					npcs[playerCount].items = new int[maxItems];
									
					
					line = br.readLine();

				//	System.out.println("Loaded npc " + playerCount + ": " + npcs[playerCount].title);
				}
			
			br.close();
			
			//Items File
			cfile = itemFile;
			fr = new FileReader(itemFile);
			br = new BufferedReader(fr);
			
			splitBy = ",";
			line = br.readLine();
			
			while(line != null)
			{
				data = line.split(splitBy);
				
				int xpos = Integer.parseInt(data[0]);
				int ypos = Integer.parseInt(data[1]);
				int heldFlag =  Integer.parseInt(data[0]);
				int npcID = Integer.parseInt(data[1]);
				
				String t = data[2];
				String d = data[3];
				
				itemCount++;//remember index 0 is blank, item 1 is index 1, etc
				items[itemCount] = new Item();
				items[itemCount].title = t;
				items[itemCount].description = d;
				items[itemCount].damage = Integer.parseInt(data[4]);
				items[itemCount].armor = Integer.parseInt(data[5]);
				
				//System.out.println("Adding " + t + " to map position " + xpos + "," + ypos); 
				
				if (heldFlag >= 0)
				{
					map[xpos][ypos].itemsHere[map[xpos][ypos].itemCount++] = itemCount;
				}
				else
				{
					npcs[npcID].items[npcs[npcID].itemCount] = itemCount;
					npcs[npcID].itemCount++;
				}
				//map[xpos][ypos] = new mapBlock(t,d,n,s,e,w);
				
				
				line = br.readLine();
			}
			
			br.close();			
			
			
		} 
		catch (IOException e)
		{
			System.out.println("Error opening file " + cfile);
		}
	}
	
	
	
}
