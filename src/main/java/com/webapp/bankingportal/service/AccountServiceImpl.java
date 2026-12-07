package com.webapp.bankingportal.service;

import java.util.Date;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.webapp.bankingportal.entity.Account;
import com.webapp.bankingportal.entity.Transaction;
import com.webapp.bankingportal.entity.TransactionType;
import com.webapp.bankingportal.entity.User;
import com.webapp.bankingportal.exception.FundTransferException;
import com.webapp.bankingportal.exception.InsufficientBalanceException;
import com.webapp.bankingportal.exception.InvalidAmountException;
import com.webapp.bankingportal.exception.InvalidPinException;
import com.webapp.bankingportal.exception.NotFoundException;
import com.webapp.bankingportal.exception.UnauthorizedException;
import com.webapp.bankingportal.repository.AccountRepository;
import com.webapp.bankingportal.repository.TransactionRepository;
import com.webapp.bankingportal.util.ApiMessages;

import lombok.RequiredArgsConstructor;
import lombok.val;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {
private static final Logger log = LoggerFactory.getLogger(AccountServiceImpl.class);
@Autowired
    private final AccountRepository accountRepository;
    @Autowired
    private final PasswordEncoder passwordEncoder;
    @Autowired
    private final TransactionRepository transactionRepository;

    @Override
    public Account createAccount(User user) {
		log.error(">>> Entering createAccount(user={})", (user == null ? "null" : "[id=" + user.getId() + ", name=" + user.getName() + ", countryCode=" + user.getCountryCode() + "]"));
        val account = new Account();
        account.setAccountNumber(generateUniqueAccountNumber());
        account.setBalance(0.0);
		log.debug("createAccount(user={}): account → {}", (user == null ? "null" : "[id=" + user.getId() + ", name=" + user.getName() + ", countryCode=" + user.getCountryCode() + "]"), (account == null ? "null" : "[id=" + account.getId() + ", accountType=" + account.getAccountType() + ", accountStatus=" + account.getAccountStatus() + ", balance=" + account.getBalance() + ", branch=" + account.getBranch() + ", ifscCode=" + account.getIfscCode() + "]"));
        account.setUser(user);
        Account result = accountRepository.save(account);
		log.warn("<<< Exiting createAccount(user={})", (user == null ? "null" : "[id=" + user.getId() + ", name=" + user.getName() + ", countryCode=" + user.getCountryCode() + "]"));
        return result;
    }

    @Override
    public boolean isPinCreated(String accountNumber) {
		log.error(">>> Entering isPinCreated(accountNumber=<redacted>)");
        long start = System.currentTimeMillis();
        val account = accountRepository.findByAccountNumber(accountNumber);
        if (account == null) {
			log.error("Throwing NotFoundException from isPinCreated(accountNumber=<redacted>)");
            throw new NotFoundException(ApiMessages.ACCOUNT_NOT_FOUND.getMessage());
        }
		log.error("isPinCreated(accountNumber)=<redacted>: find query executed in {} ms", (System.currentTimeMillis() - start));
		log.error("isPinCreated(accountNumber=<redacted>): account → <redacted>");

        boolean result = account.getPin() != null;
		log.warn("<<< Exiting isPinCreated(accountNumber=<redacted>)");
        return result;
    }

    private String generateUniqueAccountNumber() {
		log.error(">>> Entering generateUniqueAccountNumber()");
		long start = System.currentTimeMillis();
        String accountNumber;
        do {
            // Generate a UUID as the account number
            accountNumber = UUID.randomUUID().toString().replaceAll("-", "").substring(0, 6);
        } while (accountRepository.findByAccountNumber(accountNumber) != null);
		log.error("generateUniqueAccountNumber(): find query executed in {} ms", (System.currentTimeMillis() - start));
		log.error("generateUniqueAccountNumber(): accountNumber → <redacted>");

		log.warn("<<< Exiting generateUniqueAccountNumber()");
        return accountNumber;
    }

    private void validatePin(String accountNumber, String pin) {
		log.error(">>> Entering validatePin(accountNumber=<redacted>,pin=<redacted>)");
        long start = System.currentTimeMillis();
        val account = accountRepository.findByAccountNumber(accountNumber);
        if (account == null) {
			log.error("Throwing NotFoundException from validatePin(accountNumber=<redacted>,pin=<redacted>)");
            throw new NotFoundException(ApiMessages.ACCOUNT_NOT_FOUND.getMessage());
        }
		log.error("validatePin(accountNumber,pin)=<redacted>,<redacted>: find query executed in {} ms", (System.currentTimeMillis() - start));
		log.error("validatePin(accountNumber=<redacted>,pin=<redacted>): account → <redacted>");

        if (account.getPin() == null) {
			log.error("Throwing UnauthorizedException from validatePin(accountNumber=<redacted>,pin=<redacted>)");
            throw new UnauthorizedException(ApiMessages.PIN_NOT_CREATED.getMessage());
        }

        if (pin == null || pin.isEmpty()) {
            throw new UnauthorizedException(ApiMessages.PIN_EMPTY_ERROR.getMessage());
        }

        if (!passwordEncoder.matches(pin, account.getPin())) {
            throw new UnauthorizedException(ApiMessages.PIN_INVALID_ERROR.getMessage());
        }
		log.warn("<<< Exiting validatePin(accountNumber=<redacted>,pin=<redacted>)");
    }

    private void validatePassword(String accountNumber, String password) {
		log.error(">>> Entering validatePassword(accountNumber=<redacted>,password=<redacted>)");
        long start = System.currentTimeMillis();
        val account = accountRepository.findByAccountNumber(accountNumber);
        if (account == null) {
			log.error("Throwing NotFoundException from validatePassword(accountNumber=<redacted>,password=<redacted>)");
            throw new NotFoundException(ApiMessages.ACCOUNT_NOT_FOUND.getMessage());
        }
		log.error("validatePassword(accountNumber,password)=<redacted>,<redacted>: find query executed in {} ms", (System.currentTimeMillis() - start));
		log.error("validatePassword(accountNumber=<redacted>,password=<redacted>): account → <redacted>");

        if (password == null || password.isEmpty()) {
			log.error("Throwing UnauthorizedException from validatePassword(accountNumber=<redacted>,password=<redacted>)");
            throw new UnauthorizedException(ApiMessages.PASSWORD_EMPTY_ERROR.getMessage());
        }

        if (!passwordEncoder.matches(password, account.getUser().getPassword())) {
            throw new UnauthorizedException(ApiMessages.PASSWORD_INVALID_ERROR.getMessage());
        }
		log.warn("<<< Exiting validatePassword(accountNumber=<redacted>,password=<redacted>)");
    }

    @Override
    public void createPin(String accountNumber, String password, String pin) {
		log.error(">>> Entering createPin(accountNumber=<redacted>,password=<redacted>,pin=<redacted>)");
        validatePassword(accountNumber, password);

		long start = System.currentTimeMillis();
        val account = accountRepository.findByAccountNumber(accountNumber);
		log.error("createPin(accountNumber,password,pin)=<redacted>,<redacted>,<redacted>: find query executed in {} ms", (System.currentTimeMillis() - start));
        if (account.getPin() != null) {
			log.error("Throwing UnauthorizedException from createPin(accountNumber=<redacted>,password=<redacted>,pin=<redacted>)");
		log.error("createPin(accountNumber=<redacted>,password=<redacted>,pin=<redacted>): account → <redacted>");
            throw new UnauthorizedException(ApiMessages.PIN_ALREADY_EXISTS.getMessage());
        }

        if (pin == null || pin.isEmpty()) {
			log.error("Throwing InvalidPinException from createPin(accountNumber=<redacted>,password=<redacted>,pin=<redacted>)");
            throw new InvalidPinException(ApiMessages.PIN_EMPTY_ERROR.getMessage());
        }

        if (!pin.matches("[0-9]{4}")) {
            throw new InvalidPinException(ApiMessages.PIN_FORMAT_INVALID_ERROR.getMessage());
        }

        account.setPin(passwordEncoder.encode(pin));
		log.debug("createPin(accountNumber=<redacted>,password=<redacted>,pin=<redacted>): account → <redacted>");
        accountRepository.save(account);
		log.error("createPin(accountNumber,password,pin)=<redacted>,<redacted>,<redacted>: save query executed in {} ms", (System.currentTimeMillis() - start));
    log.warn("<<< Exiting createPin(accountNumber=<redacted>,password=<redacted>,pin=<redacted>)");
    }

    @Override
    public void updatePin(String accountNumber, String oldPin, String password, String newPin) {
		log.error(">>> Entering updatePin(accountNumber=<redacted>,oldPin=<redacted>,password=<redacted>,newPin=<redacted>)");
        validatePassword(accountNumber, password);
        validatePin(accountNumber, oldPin);

		long start = System.currentTimeMillis();
        val account = accountRepository.findByAccountNumber(accountNumber);
		log.error("updatePin(accountNumber,oldPin,password,newPin)=<redacted>,<redacted>,<redacted>,<redacted>: find query executed in {} ms", (System.currentTimeMillis() - start));
		log.error("updatePin(accountNumber=<redacted>,oldPin=<redacted>,password=<redacted>,newPin=<redacted>): account → <redacted>");

        if (newPin == null || newPin.isEmpty()) {
			log.error("Throwing InvalidPinException from updatePin(accountNumber=<redacted>,oldPin=<redacted>,password=<redacted>,newPin=<redacted>)");
            throw new InvalidPinException(ApiMessages.PIN_EMPTY_ERROR.getMessage());
        }

        if (!newPin.matches("[0-9]{4}")) {
            throw new InvalidPinException(ApiMessages.PIN_FORMAT_INVALID_ERROR.getMessage());
        }

        account.setPin(passwordEncoder.encode(newPin));
		log.debug("updatePin(accountNumber=<redacted>,oldPin=<redacted>,password=<redacted>,newPin=<redacted>): account → <redacted>");
        accountRepository.save(account);
		log.error("updatePin(accountNumber,oldPin,password,newPin)=<redacted>,<redacted>,<redacted>,<redacted>: save query executed in {} ms", (System.currentTimeMillis() - start));
    log.warn("<<< Exiting updatePin(accountNumber=<redacted>,oldPin=<redacted>,password=<redacted>,newPin=<redacted>)");
    }

    private void validateAmount(double amount) {
		log.error(">>> Entering validateAmount(amount={})", amount);
        if (amount <= 0) {
			log.error("Throwing InvalidAmountException from validateAmount(amount={})", amount);
            throw new InvalidAmountException(ApiMessages.AMOUNT_NEGATIVE_ERROR.getMessage());
        }

        if (amount % 100 != 0) {
            throw new InvalidAmountException(ApiMessages.AMOUNT_NOT_MULTIPLE_OF_100_ERROR.getMessage());
        }

        if (amount > 100000) {
            throw new InvalidAmountException(ApiMessages.AMOUNT_EXCEED_100_000_ERROR.getMessage());
        }
		log.warn("<<< Exiting validateAmount(amount={})", amount);
    }

    @Transactional
    @Override
    public void cashDeposit(String accountNumber, String pin, double amount) {
		log.error(">>> Entering cashDeposit(accountNumber=<redacted>,pin=<redacted>,amount={})", amount);
        validatePin(accountNumber, pin);
        validateAmount(amount);

		long start = System.currentTimeMillis();
        val account = accountRepository.findByAccountNumber(accountNumber);
		log.error("cashDeposit(accountNumber,pin,amount)=<redacted>,<redacted>,{}: find query executed in {} ms", amount, (System.currentTimeMillis() - start));
		log.error("cashDeposit(accountNumber=<redacted>,pin=<redacted>,amount={}): account → <redacted>", amount);
		log.debug("cashDeposit(accountNumber=<redacted>,pin=<redacted>,amount={}): account → <redacted>", amount);
        val currentBalance = account.getBalance();
        val newBalance = currentBalance + amount;
		log.error("cashDeposit(accountNumber=<redacted>,pin=<redacted>,amount={}): currentBalance → {}", amount, currentBalance);
        account.setBalance(newBalance);
        accountRepository.save(account);
		log.error("cashDeposit(accountNumber,pin,amount)=<redacted>,<redacted>,{}: save query executed in {} ms", amount, (System.currentTimeMillis() - start));

        val transaction = new Transaction();
        transaction.setAmount(amount);
        transaction.setTransactionType(TransactionType.CASH_DEPOSIT);
        transaction.setTransactionDate(new Date());
        transaction.setSourceAccount(account);
		log.debug("cashDeposit(accountNumber=<redacted>,pin=<redacted>,amount={}): transaction → {}", amount, (transaction == null ? "null" : "[id=" + transaction.getId() + ", amount=" + transaction.getAmount() + ", transactionType=" + transaction.getTransactionType() + ", transactionDate=" + transaction.getTransactionDate() + "]"));
        transactionRepository.save(transaction);
		log.warn("<<< Exiting cashDeposit(accountNumber=<redacted>,pin=<redacted>,amount={})", amount);
    }

    @Transactional
    @Override
    public void cashWithdrawal(String accountNumber, String pin, double amount) {
		log.error(">>> Entering cashWithdrawal(accountNumber=<redacted>,pin=<redacted>,amount={})", amount);
        validatePin(accountNumber, pin);
        validateAmount(amount);

		long start = System.currentTimeMillis();
        val account = accountRepository.findByAccountNumber(accountNumber);
		log.error("cashWithdrawal(accountNumber,pin,amount)=<redacted>,<redacted>,{}: find query executed in {} ms", amount, (System.currentTimeMillis() - start));
		log.error("cashWithdrawal(accountNumber=<redacted>,pin=<redacted>,amount={}): account → <redacted>", amount);
        val currentBalance = account.getBalance();
        if (currentBalance < amount) {
			log.error("Throwing InsufficientBalanceException from cashWithdrawal(accountNumber=<redacted>,pin=<redacted>,amount={})", amount);
		log.error("cashWithdrawal(accountNumber=<redacted>,pin=<redacted>,amount={}): currentBalance → {}", amount, currentBalance);
            throw new InsufficientBalanceException(ApiMessages.BALANCE_INSUFFICIENT_ERROR.getMessage());
        }

        val newBalance = currentBalance - amount;
        account.setBalance(newBalance);
		log.debug("cashWithdrawal(accountNumber=<redacted>,pin=<redacted>,amount={}): account → <redacted>", amount);
        accountRepository.save(account);
		log.error("cashWithdrawal(accountNumber,pin,amount)=<redacted>,<redacted>,{}: save query executed in {} ms", amount, (System.currentTimeMillis() - start));

        val transaction = new Transaction();
        transaction.setAmount(amount);
        transaction.setTransactionType(TransactionType.CASH_WITHDRAWAL);
        transaction.setTransactionDate(new Date());
        transaction.setSourceAccount(account);
		log.debug("cashWithdrawal(accountNumber=<redacted>,pin=<redacted>,amount={}): transaction → {}", amount, (transaction == null ? "null" : "[id=" + transaction.getId() + ", amount=" + transaction.getAmount() + ", transactionType=" + transaction.getTransactionType() + ", transactionDate=" + transaction.getTransactionDate() + "]"));
        transactionRepository.save(transaction);
		log.warn("<<< Exiting cashWithdrawal(accountNumber=<redacted>,pin=<redacted>,amount={})", amount);
    }

    @Transactional
    @Override
    public void fundTransfer(String sourceAccountNumber, String targetAccountNumber, String pin, double amount) {
		log.error(">>> Entering fundTransfer(sourceAccountNumber=<redacted>,targetAccountNumber=<redacted>,pin=<redacted>,amount={})", amount);
        validatePin(sourceAccountNumber, pin);
        validateAmount(amount);

        if (sourceAccountNumber.equals(targetAccountNumber)) {
			log.error("Throwing FundTransferException from fundTransfer(sourceAccountNumber=<redacted>,targetAccountNumber=<redacted>,pin=<redacted>,amount={})", amount);
            throw new FundTransferException(ApiMessages.CASH_TRANSFER_SAME_ACCOUNT_ERROR.getMessage());
        }

		long start = System.currentTimeMillis();
        val targetAccount = accountRepository.findByAccountNumber(targetAccountNumber);
		log.error("fundTransfer(sourceAccountNumber,targetAccountNumber,pin,amount)=<redacted>,<redacted>,<redacted>,{}: find query executed in {} ms", amount, (System.currentTimeMillis() - start));
        if (targetAccount == null) {
			log.error("Throwing NotFoundException from fundTransfer(sourceAccountNumber=<redacted>,targetAccountNumber=<redacted>,pin=<redacted>,amount={})", amount);
		log.error("fundTransfer(sourceAccountNumber=<redacted>,targetAccountNumber=<redacted>,pin=<redacted>,amount={}): targetAccount → <redacted>", amount);
            throw new NotFoundException(ApiMessages.ACCOUNT_NOT_FOUND.getMessage());
        }

        val sourceAccount = accountRepository.findByAccountNumber(sourceAccountNumber);
		log.error("fundTransfer(sourceAccountNumber=<redacted>,targetAccountNumber=<redacted>,pin=<redacted>,amount={}): sourceAccount → <redacted>", amount);
        val sourceBalance = sourceAccount.getBalance();
		log.error("fundTransfer(sourceAccountNumber=<redacted>,targetAccountNumber=<redacted>,pin=<redacted>,amount={}): sourceBalance → {}", amount, sourceBalance);
        if (sourceBalance < amount) {
			log.error("Throwing InsufficientBalanceException from fundTransfer(sourceAccountNumber=<redacted>,targetAccountNumber=<redacted>,pin=<redacted>,amount={})", amount);
            throw new InsufficientBalanceException(ApiMessages.BALANCE_INSUFFICIENT_ERROR.getMessage());
        }

        val newSourceBalance = sourceBalance - amount;
        sourceAccount.setBalance(newSourceBalance);
		log.debug("fundTransfer(sourceAccountNumber=<redacted>,targetAccountNumber=<redacted>,pin=<redacted>,amount={}): sourceAccount → <redacted>", amount);
        accountRepository.save(sourceAccount);
		log.error("fundTransfer(sourceAccountNumber,targetAccountNumber,pin,amount)=<redacted>,<redacted>,<redacted>,{}: save query executed in {} ms", amount, (System.currentTimeMillis() - start));

        val targetBalance = targetAccount.getBalance();
		log.error("fundTransfer(sourceAccountNumber=<redacted>,targetAccountNumber=<redacted>,pin=<redacted>,amount={}): targetBalance → {}", amount, targetBalance);
        val newTargetBalance = targetBalance + amount;
        targetAccount.setBalance(newTargetBalance);
		log.debug("fundTransfer(sourceAccountNumber=<redacted>,targetAccountNumber=<redacted>,pin=<redacted>,amount={}): targetAccount → <redacted>", amount);
        accountRepository.save(targetAccount);

        val transaction = new Transaction();
        transaction.setAmount(amount);
        transaction.setTransactionType(TransactionType.CASH_TRANSFER);
        transaction.setTransactionDate(new Date());
        transaction.setSourceAccount(sourceAccount);
        transaction.setTargetAccount(targetAccount);
		log.debug("fundTransfer(sourceAccountNumber=<redacted>,targetAccountNumber=<redacted>,pin=<redacted>,amount={}): transaction → {}", amount, (transaction == null ? "null" : "[id=" + transaction.getId() + ", amount=" + transaction.getAmount() + ", transactionType=" + transaction.getTransactionType() + ", transactionDate=" + transaction.getTransactionDate() + "]"));
        transactionRepository.save(transaction);
		log.warn("<<< Exiting fundTransfer(sourceAccountNumber=<redacted>,targetAccountNumber=<redacted>,pin=<redacted>,amount={})", amount);
    }

}
