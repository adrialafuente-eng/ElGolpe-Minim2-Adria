package edu.upc.dsa.services;

import edu.upc.dsa.dto.FaqTO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.apache.log4j.Logger;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.GenericEntity;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.List;

@Api(value = "/elgolpe/faqs", description = "Preguntas frecuentes")
@Path("/elgolpe/faqs")
public class FaqsService {

    final static Logger logger = Logger.getLogger(FaqsService.class);

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @ApiOperation(value = "Lista de preguntas frecuentes")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Lista de FAQs", response = FaqTO.class, responseContainer = "List")
    })
    public Response getFaqs() {
        logger.info("GET /faqs");

        List<FaqTO> faqs = new ArrayList<>();
        faqs.add(new FaqTO("15/12/2026", "¿Cómo puedo pasar el primer museo?",
                "Debes coger la llave que está detrás del cofre antes de que pase el vigilante", "admin"));
        faqs.add(new FaqTO("16/12/2026", "¿Cómo consigo monedas?",
                "Completando museos. Con las monedas puedes comprar objetos en la tienda", "admin"));
        faqs.add(new FaqTO("17/12/2026", "¿Puedo jugar un nivel sin haber ganado el anterior?",
                "No, los niveles se juegan en orden", "admin"));

        logger.info("faqs enviadas: " + faqs.size());
        GenericEntity<List<FaqTO>> entity = new GenericEntity<List<FaqTO>>(faqs) {};
        return Response.status(200).entity(entity).build();
    }
}