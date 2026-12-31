package es.us.dp1.lx_xy_24_25.Rocodromo.user;

import java.security.Principal;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.us.dp1.lx_xy_24_25.Rocodromo.auth.payload.response.MessageResponse;
import es.us.dp1.lx_xy_24_25.Rocodromo.configuration.services.UserDetailsImpl;
import org.springframework.web.bind.annotation.RequestParam;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;


@RestController
@RequestMapping("/api/v1/currentuser")
public class CurrentRestController {

    @Operation(summary = "Get current session information", description = "Returns a diagnostic message containing the current account ID and username when a JWT is supplied; anonymous access is allowed.", tags = "Session",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponse(responseCode = "200", description = "Session information", content = @Content(mediaType = "application/json", schema = @Schema(implementation = MessageResponse.class)))
    @GetMapping
    public ResponseEntity<MessageResponse> getCurrentUser(Principal principal){
        String currentUserInfo = "-------";
        UsernamePasswordAuthenticationToken principalToken;

        UserDetailsImpl user;


        if(principal !=null){
            principalToken =(UsernamePasswordAuthenticationToken) principal;
            user = (UserDetailsImpl) principalToken.getPrincipal();
            currentUserInfo = ">> currentUserInfo Id: " + user.getId()
                      + "- Username: " + user.getUsername();
        }
        else{
            currentUserInfo = ">> currentUserInfo: Principal Null ";
        }
        return new ResponseEntity<MessageResponse>(new MessageResponse(currentUserInfo), HttpStatus.OK);

    }

    @Operation(summary = "Legacy diagnostic endpoint", description = "Returns an empty string. Retained for compatibility.", tags = "Session", deprecated = true)
    @ApiResponse(responseCode = "200", description = "Empty text", content = @Content(mediaType = "text/plain", schema = @Schema(implementation = String.class)))
    @GetMapping("path")
    public String getMethodName(@RequestParam String param) {
        return new String();
    }
    
}
