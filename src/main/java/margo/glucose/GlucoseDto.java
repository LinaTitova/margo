package margo.glucose;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GlucoseDto {
    Double glucoseLevel;
    LocalDateTime timestamp;
}
