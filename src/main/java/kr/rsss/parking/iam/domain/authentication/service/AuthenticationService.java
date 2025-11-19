package kr.rsss.parking.iam.domain.authentication.service;

import kr.rsss.parking.iam.domain.authentication.model.UserCredentials;
import kr.rsss.parking.iam.domain.authentication.repository.UserCredentialsRepository;
import kr.rsss.parking.iam.domain.global.result.EndResults;
import kr.rsss.parking.iam.domain.global.result.exception.ResultException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final UserCredentialsRepository userCredentialsRepository;

    public UserCredentials findUserCredentialsByUserId(String id) {
        UserCredentials credentials = userCredentialsRepository.findUserCredentialsById(id);
        if (credentials == null) {
            throw new ResultException(EndResults.ID_NOT_EXISTED);
        }

        return credentials;
    }
}
