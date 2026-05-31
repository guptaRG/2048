import entity.GameEntity;
import model.enums.GameStatus;
import model.enums.MergeStrategy;
import model.enums.PlayerMove;
import model.request.CreateGameRequest;
import repository.inmemory.GameRepository;
import repository.inmemory.TileRepository;
import service.GameService;
import service.GameServiceImplV1;
import service.TileService;
import service.TileServiceImplV1;
import service.merge.MergeService;
import service.merge.MergeServiceImplV1;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        try {
            // Repository init
            TileRepository tileRepository = new TileRepository();
            GameRepository gameRepository = new GameRepository();

            // Service init
            MergeService mergeService = new MergeServiceImplV1(tileRepository);
            TileService tileService = new TileServiceImplV1(tileRepository);
            GameService gameService = new GameServiceImplV1(gameRepository, tileRepository, tileService, mergeService);
            // Entity init
            GameEntity game = gameService.create(new CreateGameRequest(2048L, 2, 4, 4,
                    MergeStrategy.LAST_FIRST));

            System.out.println();
            gameService.print(game);

            while (game.getStatus() == GameStatus.IN_PROGRESS || game.getStatus() == GameStatus.CREATED) {
                String movementChar = sc.nextLine();
                switch (movementChar.charAt(0)) {
                    case 'L':
                        game = gameService.swipe(game, PlayerMove.LEFT);
                        break;
                    case 'U':
                        game = gameService.swipe(game, PlayerMove.UP);
                        break;
                    case 'D':
                        game = gameService.swipe(game, PlayerMove.DOWN);
                        break;
                    case 'R':
                        game = gameService.swipe(game, PlayerMove.RIGHT);
                        break;
                    default:
                        System.out.println("Invalid movement");
                }
                gameService.print(game);
            }
            if (game.getStatus() == GameStatus.WON) {
                System.out.println("Congratulations! You won!");
            } else if (game.getStatus() == GameStatus.LOST) {
                System.out.println("Better Luck Next Time! You lost!");
            }
        } catch (Exception e) {
            System.out.printf("Failed: %s\n", e.getMessage());
        }
    }
}
