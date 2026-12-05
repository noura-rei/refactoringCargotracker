package org.eclipse.cargotracker.infrastructure.routing;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.annotation.Resource;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MediaType;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.eclipse.pathfinder.api.TransitPath;

@ApplicationScoped
public class GraphTraversalClient {

  @Resource(lookup = "java:app/configuration/GraphTraversalUrl")
  private String graphTraversalUrl;

  private Client client;
  private WebTarget graphTraversalResource;

  @jakarta.inject.Inject private Logger logger;

  @PostConstruct
  public void init() {
    client = ClientBuilder.newClient();
    graphTraversalResource = client.target(graphTraversalUrl);
    logger.log(
        Level.INFO, "Graph traversal URL to be used for the REST client: {0}", graphTraversalUrl);
  }

  public List<TransitPath> findRoutes(String originUnLocode, String destinationUnLocode) {
    return graphTraversalResource
        .queryParam("origin", originUnLocode)
        .queryParam("destination", destinationUnLocode)
        .request(MediaType.APPLICATION_JSON_TYPE)
        .get(new GenericType<List<TransitPath>>() {});
  }

  @PreDestroy
  public void cleanup() {
    if (client != null) {
      client.close();
    }
  }
}
