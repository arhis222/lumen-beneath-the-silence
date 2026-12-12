package fr.gl2.lumen;

import fr.gl2.lumen.model.*;
import fr.gl2.lumen.view.Camera;

/** Regression checks for expanded geometry, camera bounds, collisions and return passages. */
public final class WorldChecks {
    private static void require(boolean result,String description) {
        if(!result)throw new AssertionError(description);
    }
    public static void verify() {
        World.Room hall=World.ROOMS.get(1),lanterns=World.ROOMS.get(8);
        require(hall.walkable(700,126)&&!hall.walkable(700,210),"Long hall has a narrow floor and solid void");
        require(lanterns.walkable(240,330)&&!lanterns.walkable(130,330),"Vertical corridor cannot be crossed through its walls");
        require(!World.ROOMS.get(9).walkable(110,94),"Bookshelf footprint blocks walking");
        for(World.Room room:World.ROOMS)for(World.Prop prop:room.props()) {
            require(room.walkable(prop.x(),prop.y()),"Every interaction landmark is reachable: "+room.name()+" / "+prop.name());
            if(prop.kind()==World.Kind.DOOR) {
                World.Room next=World.ROOMS.get(prop.destination());
                World.Prop back=next.props().stream().filter(p->p.kind()==World.Kind.DOOR&&p.destination()==room.id()).findFirst().orElseThrow();
                double x=back.x(),y=back.y();
                if(x<50)x=52;else if(x>next.width()-50)x=next.width()-55;
                else if(y<40)y=52;else y=next.height()-43;
                require(next.walkable(x,y),"Room entry must be on the floor: "+next.name());
            }
        }
        Camera camera=new Camera();camera.follow(hall,240,126,0);
        require(camera.x()==0&&camera.y()==0,"Small entrance view starts at the room edge");
        for(int i=1;i<200;i++)camera.follow(hall,930,126,i*.02);
        require(camera.x()==480&&camera.y()==0,"Horizontal camera stops at the far boundary");
        camera.follow(lanterns,240,557,5);
        require(camera.x()==0&&camera.y()==360,"Tall-room camera resets to the matching entrance");
        for(int i=1;i<200;i++)camera.follow(lanterns,240,28,5+i*.02);
        require(camera.y()==0,"Camera reaches the top without showing outside the world");
        camera.follow(World.ROOMS.get(0),240,195,10);
        require(camera.x()==0&&camera.y()==0,"Returning to a small room resets the camera");
        GameModel traveler=new GameModel();
        traveler.installCheckpoint(new GameModel.SaveData(1,932,126,24,0,false,false,false,false,false,0,0));
        traveler.continueGame();traveler.move(1,0,.05,false);
        require(traveler.transitioning()&&traveler.room().id()==1,"Walking into an open exit starts the fade before changing rooms");
        double before=traveler.x();traveler.move(-1,0,.05,false);
        require(traveler.x()==before,"Input cannot move the player during a room transition");
        traveler.togglePause();traveler.tick(.05);
        require(traveler.transitionOpacity()==0,"Pause freezes the room transition");traveler.togglePause();
        for(int i=0;i<4;i++)traveler.tick(.05);
        require(traveler.room().id()==2&&traveler.x()==52&&traveler.y()==126,"East exit arrives at the matching west entrance");
        for(int i=0;i<4;i++)traveler.tick(.05);
        require(!traveler.transitioning(),"The room fade finishes without repeating the exit");
        traveler.move(1,0,.05,false);
        require(traveler.room().id()==2&&!traveler.transitioning(),"Walking away from the entrance does not bounce back");
        GameModel locked=new GameModel();
        locked.installCheckpoint(new GameModel.SaveData(1,240,29,24,0,false,false,false,false,false,0,0));locked.continueGame();
        locked.move(0,-1,.05,false);
        require(locked.room().id()==1&&locked.mode()==GameModel.Mode.DIALOGUE&&!locked.transitioning(),"Automatic exits preserve locked-gate rules");
        int[][] exits={{0,240,29,0,-1,1},{2,29,126,-1,0,1},{1,240,223,0,1,0},{8,240,583,0,1,6}};
        for(int[] exit:exits) {
            GameModel model=new GameModel();model.installCheckpoint(new GameModel.SaveData(exit[0],exit[1],exit[2],24,0,false,false,false,true,true,2,0));model.continueGame();
            model.move(exit[3],exit[4],.05,false);
            require(model.transitioning(),"Exit works even when a long frame overshoots the threshold");
            for(int i=0;i<8;i++)model.tick(.05);
            require(model.room().id()==exit[5],"Directional automatic exit reaches the expected room");
        }
        System.out.println("PASS: expanded geometry, furniture collisions, reciprocal entrances and camera bounds");
    }
}
