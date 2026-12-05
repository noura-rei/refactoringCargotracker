package org.eclipse.cargotracker.interfaces.booking.rest;

import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.List;
import org.eclipse.cargotracker.interfaces.booking.facade.CargoBookingFacade;
import org.eclipse.cargotracker.interfaces.booking.facade.CargoQueryFacade;
import org.eclipse.cargotracker.interfaces.booking.facade.dto.CargoRoute;

/**
 * REST access to cargo booking, used by the JavaFX client.
 *
 * <ul>
 *   <li>GET /rest/cargos : list all cargos
 *   <li>POST /rest/cargos : book a cargo, body {"origin": "SESTO", "destination": "FIHEL",
 *       "arrivalDeadline": "2027-03-03"}, answers 201 {"trackingId": "..."}
 * </ul>
 */
@Stateless
@Path("/cargos")
public class CargoResource {

  @Inject private CargoQueryFacade cargoQueryFacade;
  @Inject private CargoBookingFacade cargoBookingFacade;

  @GET
  @Produces(MediaType.APPLICATION_JSON)
  public List<CargoRoute> listCargos() {
    return cargoQueryFacade.listAllCargos();
  }

  @POST
  @Consumes(MediaType.APPLICATION_JSON)
  @Produces(MediaType.APPLICATION_JSON)
  public Response bookCargo(
      @NotNull(message = "Missing booking request.") @Valid BookCargoRequest request) {
    try {
      LocalDate deadline = LocalDate.parse(request.getArrivalDeadline());
      String trackingId =
          cargoBookingFacade.bookNewCargo(request.getOrigin(), request.getDestination(), deadline);
      return Response.status(Response.Status.CREATED).entity(new BookedCargo(trackingId)).build();
    } catch (DateTimeException | IllegalArgumentException e) {
      return Response.status(Response.Status.BAD_REQUEST)
          .entity(new ErrorMessage("Invalid booking request: " + e.getMessage()))
          .build();
    }
  }

  /** JSON body of a booking request. */
  public static class BookCargoRequest {

    @NotBlank(message = "Missing origin.")
    @Size(min = 5, max = 5, message = "The origin must be a five-character UN/LOCODE.")
    private String origin;

    @NotBlank(message = "Missing destination.")
    @Size(min = 5, max = 5, message = "The destination must be a five-character UN/LOCODE.")
    private String destination;

    @NotBlank(message = "Missing arrival deadline (yyyy-MM-dd).")
    private String arrivalDeadline;

    public String getOrigin() {
      return origin;
    }

    public void setOrigin(String origin) {
      this.origin = origin;
    }

    public String getDestination() {
      return destination;
    }

    public void setDestination(String destination) {
      this.destination = destination;
    }

    public String getArrivalDeadline() {
      return arrivalDeadline;
    }

    public void setArrivalDeadline(String arrivalDeadline) {
      this.arrivalDeadline = arrivalDeadline;
    }
  }

  /** JSON answer of a successful request. */
  public static class BookedCargo {

    private String trackingId;

    public BookedCargo() {}

    public BookedCargo(String trackingId) {
      this.trackingId = trackingId;
    }

    public String getTrackingId() {
      return trackingId;
    }

    public void setTrackingId(String trackingId) {
      this.trackingId = trackingId;
    }
  }

  /** JSON answer of a refused request. */
  public static class ErrorMessage {

    private String message;

    public ErrorMessage() {}

    public ErrorMessage(String message) {
      this.message = message;
    }

    public String getMessage() {
      return message;
    }

    public void setMessage(String message) {
      this.message = message;
    }
  }
}
