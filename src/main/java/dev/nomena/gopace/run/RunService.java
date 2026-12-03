package dev.nomena.gopace.run;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RunService {
    private final RunRepository runRepository;

    public RunService(RunRepository runRepository){
        this.runRepository = runRepository;
    }

    @Transactional
    public RunResponse create(CreateRunRequest runRequest){
        Run run = new Run(
                runRequest.startedAt(),
                runRequest.distanceM(),
                runRequest.durationS(),
                runRequest.elevationGainM(),
                runRequest.avgHr(),
                runRequest.source()
        );
        if(runRequest.laps() != null){
            for (CreateLapRequest lap : runRequest.laps()) {
                run.addLap(new Lap(
                        lap.lapIndex(),
                        lap.distanceM(),
                        lap.durationS(),
                        lap.avgHr()
                ));
            }
        }
        Run saved = this.runRepository.save(run);
        return RunResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<RunSummaryResponse> findAll(){
        return runRepository.findAll(Sort.by(Sort.Direction.DESC, "startedAt"))
                .stream()
                .map(RunSummaryResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public RunResponse findById(Long id){
        return runRepository.findWithLapsById(id)
                .map(RunResponse::from)
                .orElseThrow(() -> new RunNotFoundException(id));
    }

}
