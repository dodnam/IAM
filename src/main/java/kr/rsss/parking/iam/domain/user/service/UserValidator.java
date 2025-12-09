package kr.rsss.parking.iam.domain.user.service;

import kr.rsss.parking.iam.domain.authentication.model.UserCredentials;
import kr.rsss.parking.iam.global.commons.U;
import kr.rsss.parking.iam.global.result.EndResults;
import kr.rsss.parking.iam.global.result.exception.ResultException;
import kr.rsss.parking.iam.domain.user.repository.UserRepository;
import org.springframework.stereotype.Component;

@Component
public class UserValidator {
    private final UserRepository userRepository;

    public UserValidator(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public void validateMyPassword(String username, String myPassword, UserCredentials userCredentials) {
        if (userCredentials.getUsername().equals(username)) {
            if (myPassword == null) {
                throw U.getFieldBindingException("passwordNow", null, EndResults.PASSWORD_EMPTY_MY.getMessage());
            }

            if (!userCredentials.isMatched(myPassword)) {
                throw new ResultException(EndResults.PASSWORD_MISMATCHED);
            }
        } else {
            throw new ResultException(EndResults.BAD_REQUEST);
        }
    }

    public void checkDuplicateUsername(String username) {
        if (userRepository.isUsernameDuplicated(username)) {
            String errorMessage = String.format(EndResults.RESOURCE_CONFLICT_VALUE, username);

            throw new ResultException(EndResults.RESOURCE_CONFLICT, errorMessage);
        }
    }
}
