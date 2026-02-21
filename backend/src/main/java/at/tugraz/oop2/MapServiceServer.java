package at.tugraz.oop2;

import at.tugraz.oop2.dal.DataAccessor;
import at.tugraz.oop2.mock.OsmData;
import com.google.common.base.Stopwatch;
import io.grpc.Server;
import io.grpc.ServerBuilder;

import java.io.File;
import java.io.IOException;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;

import static at.tugraz.oop2.utils.Utilities.isValidPort;
import static at.tugraz.oop2.utils.Utilities.throwIf;


public class MapServiceServer {
    private static final Logger logger = Logger.getLogger(MapServiceServer.class.getName());

    public static void main(String[] args) throws IOException, InterruptedException {
        int port = 8020;

        try {
            String portAsString = System.getenv("JMAP_BACKEND_PORT");
            throwIf(portAsString.strip().startsWith("+"), NumberFormatException::new);

            int potentialPort = Integer.parseUnsignedInt(portAsString);
            throwIf(!isValidPort(potentialPort), NumberFormatException::new);

            port = potentialPort;
        } catch (NumberFormatException | NullPointerException ignored) {}

        String osmFile = System.getenv()
                .getOrDefault("JMAP_BACKEND_OSMFILE", "data/styria_reduced.osm"); // graz_tiny_reduced | styria_reduced

        OsmData osmData = new OsmData();
        OsmLoader loader = new OsmLoader(osmData);
        File fileToParse = new File(osmFile);

        try {
            loader.load(fileToParse);
        }
        catch (RuntimeException e) {
            return;
        }

        logger.info("Starting backend...");
        MapLogger.backendStartup(port, osmFile);

        RouteGraph routeGraph = new RouteGraph(osmData);
        // gRPC Server
        Server server = ServerBuilder.forPort(port)
                .addService(new OsmServiceImpl(osmData, routeGraph))
                .build();
        server.start();

        DataAccessor.getInstance().init(osmData);

        Stopwatch stopwatch = Stopwatch.createStarted();
        routeGraph.buildGraph();
        stopwatch.stop();
        //System.out.println("DEBUG: RouteGraph finished building after " + stopwatch.elapsed(TimeUnit.MILLISECONDS) + " ms");

        // correct logging numbers: 15110 nodes, 63225 ways, 892 relations
        MapLogger.backendLoadFinished(osmData.getUnreferencedNodeCount(), osmData.getUnreferencedWayCount(), osmData.getTotalRelationCount());

        server.awaitTermination();
        //
    }
}
