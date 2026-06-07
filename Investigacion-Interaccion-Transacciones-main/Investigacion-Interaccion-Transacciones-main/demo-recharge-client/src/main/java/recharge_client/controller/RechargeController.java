package recharge_client.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import recharge_client.dto.RechargeRequestDTO;
import recharge_client.dto.RechargeResponseCreatedDTO;
import recharge_client.dto.RechargeResponseDTO;
import recharge_client.service.RechargeService;


@RestController
@RequestMapping("/api/recharges")
@RequiredArgsConstructor
@Tag(name = "Recharge API")
public class RechargeController {
    
    private final RechargeService rechargeService;

    @GetMapping("/{transactionId}")
    @Operation(summary = "Get recharge status")
    public ResponseEntity<RechargeResponseDTO> getTransaction(
        @PathVariable("transactionId")
        String transactionId
    ){
        return ResponseEntity.ok(
            rechargeService.getTransaction(transactionId)
        );
    }

    @GetMapping
    @Operation(summary = "Getting all transactions status")
    public ResponseEntity<List<RechargeResponseDTO>> getAllTransactions(){

        return ResponseEntity.ok(
            rechargeService.getAllTransactions()
        );
    }
    
    @PostMapping
    @Operation(summary = "Create recharge transaction")
    public ResponseEntity<Map<String, Object>> recharge(
        @RequestBody RechargeRequestDTO request
    ){
        long start = System.currentTimeMillis();

        RechargeResponseCreatedDTO response = 
            rechargeService.recharge(request);

        long end = System.currentTimeMillis();

        long duration = end - start; //the quantity of milliseconds that the system need to answer the request

        Map<String, Object> result = 
            new HashMap<>();

        result.put(
            "transaction",
            response
        );

        result.put(
            "responseTimeMs",
            duration
        );

        result.put(
            "underOneSecond",
            duration < 1000
        );

        return ResponseEntity.ok(result);
    }
}
