package com.sentinelops.notification;
import jakarta.validation.Valid;import jakarta.validation.constraints.*;import org.springframework.beans.factory.annotation.Value;import org.springframework.http.*;import org.springframework.web.bind.annotation.*;import org.springframework.web.client.RestClient;import java.util.Map;
@RestController @RequestMapping("/api/v1/notifications")
public class NotificationController {
 record NotificationRequest(@NotNull Long incidentId,@NotBlank String title,@NotBlank String severity){}
 private final String webhook;
 public NotificationController(@Value("${sentinelops.webhook-url:}") String webhook){this.webhook=webhook;}
 @PostMapping public ResponseEntity<?> send(@Valid @RequestBody NotificationRequest req){
  boolean configured=webhook!=null&&!webhook.isBlank();
  if(configured){try{RestClient.create().post().uri(webhook).body(Map.of("text","SentinelOps incident #"+req.incidentId()+": "+req.title()+" ["+req.severity()+"]")).retrieve().toBodilessEntity();}
   catch(Exception e){return ResponseEntity.status(502).body(Map.of("sent",false,"error","Webhook delivery failed"));}}
  return ResponseEntity.accepted().body(Map.of("accepted",true,"webhookConfigured",configured,"incidentId",req.incidentId()));
 }
}
