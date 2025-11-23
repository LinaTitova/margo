package margo.glucose;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DirtyGlucoseData {
    Double glucoseLevel;
    LocalDateTime timestamp;
}
