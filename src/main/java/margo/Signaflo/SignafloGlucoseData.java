package margo.Signaflo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SignafloGlucoseData {

    private Double glucoseLevel;
    private LocalDateTime timestamp;

}
