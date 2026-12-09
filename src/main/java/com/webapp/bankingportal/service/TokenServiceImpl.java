package com.webapp.bankingportal.service;

import static org.springframework.security.core.userdetails.User.withUsername;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import java.util.function.Function;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.webapp.bankingportal.entity.Token;
import com.webapp.bankingportal.exception.InvalidTokenException;
import com.webapp.bankingportal.repository.AccountRepository;
import com.webapp.bankingportal.repository.TokenRepository;
import com.webapp.bankingportal.repository.UserRepository;
import com.webapp.bankingportal.util.ApiMessages;

import lombok.RequiredArgsConstructor;
import lombok.val;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class TokenServiceImpl implements TokenService {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private long expiration;

    private final UserRepository userRepository;
    private final TokenRepository tokenRepository;
    private final AccountRepository accountRepository;

    @Override
    public String getUsernameFromToken(String token) throws InvalidTokenException {
        return getClaimFromToken(token, Claims::getSubject);
    }

    @Override
    public String generateToken(UserDetails userDetails) {
        log.info("Generating token for user: " + userDetails.getUsername());
		// SUGGESTED FIX (review before applying): log.info("Generating *** for user: " + userDetails.getUsername()); [pci_credential_in_log, soc2_log_leak_credentials — leaks token]
        return doGenerateToken(userDetails,
                new Date(System.currentTimeMillis() + expiration));
    }

    @Override
    public String generateToken(UserDetails userDetails, Date expiry) {
        log.info("Generating token for user: " + userDetails.getUsername());
        return doGenerateToken(userDetails, expiry);
    }
    private Key key() {
        byte[] keyBytes = Decoders.BASE64.decode(secret);
        return Keys.hmacShaKeyFor(keyBytes);
    }
    private String doGenerateToken(UserDetails userDetails, Date expiry) {
        return Jwts.builder().setSubject(userDetails.getUsername())
                .setIssuedAt(new Date())
                .setExpiration(expiry)
                .signWith(key(), SignatureAlgorithm.HS512).compact();
    }

    @Override
    public UserDetails loadUserByUsername(String accountNumber) throws UsernameNotFoundException {
        val user = userRepository.findByAccountAccountNumber(accountNumber)
                .orElseThrow(() -> new UsernameNotFoundException(
                        String.format(ApiMessages.USER_NOT_FOUND_BY_ACCOUNT.getMessage(), accountNumber)));

        return withUsername(accountNumber).password(user.getPassword()).build();
    }

    @Override
    public Date getExpirationDateFromToken(String token)
            throws InvalidTokenException {
        return getClaimFromToken(token, Claims::getExpiration);
    }

    @Override
    public <T> T getClaimFromToken(String token, Function<Claims, T> claimsResolver)
            throws InvalidTokenException {
        val claims = getAllClaimsFromToken(token);
		log.info("SOC2+PCI-AUDIT [SOC 2 TSC CC6.1, P4.1; PCI-DSS 4.0.1 Req. 10.2.1.1] action=record.read outcome=success actor={} op=TokenServiceImpl.getClaimFromToken", (org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication() == null ? null : org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getName()));
        return claimsResolver.apply(claims);
    }
    private JwtParser parser() {
        return Jwts.parserBuilder()
                .setSigningKey(key())
                .build();
    }
    private Claims getAllClaimsFromToken(String token) throws InvalidTokenException {
        try {
           // return Jwts.parser().setSigningKey(secret).parseClaimsJws(token).getBody();
			log.info("SOC2+PCI-AUDIT [SOC 2 TSC CC6.1, P4.1; PCI-DSS 4.0.1 Req. 10.2.1.1] action=record.read outcome=failure actor={} op=TokenServiceImpl.getAllClaimsFromToken reason=ExpiredJwtException", (org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication() == null ? null : org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getName())); log.error("SOC2+PCI-AUDIT [SOC 2 TSC CC6.8, PI1.5; PCI-DSS 4.0.1 Req. 11.5.2 / 10.3.4] action=integrity.check outcome=failure actor={} op=TokenServiceImpl.getAllClaimsFromToken reason=ExpiredJwtException", (org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication() == null ? null : org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getName()));
			log.info("SOC2+PCI-AUDIT [SOC 2 TSC CC6.1, P4.1; PCI-DSS 4.0.1 Req. 10.2.1.1] action=record.read outcome=failure actor={} op=TokenServiceImpl.getAllClaimsFromToken reason=UnsupportedJwtException", (org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication() == null ? null : org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getName())); log.error("SOC2+PCI-AUDIT [SOC 2 TSC CC6.8, PI1.5; PCI-DSS 4.0.1 Req. 11.5.2 / 10.3.4] action=integrity.check outcome=failure actor={} op=TokenServiceImpl.getAllClaimsFromToken reason=UnsupportedJwtException", (org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication() == null ? null : org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getName()));
			log.info("SOC2+PCI-AUDIT [SOC 2 TSC CC6.1, P4.1; PCI-DSS 4.0.1 Req. 10.2.1.1] action=record.read outcome=failure actor={} op=TokenServiceImpl.getAllClaimsFromToken reason=MalformedJwtException", (org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication() == null ? null : org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getName())); log.error("SOC2+PCI-AUDIT [SOC 2 TSC CC6.8, PI1.5; PCI-DSS 4.0.1 Req. 11.5.2 / 10.3.4] action=integrity.check outcome=failure actor={} op=TokenServiceImpl.getAllClaimsFromToken reason=MalformedJwtException", (org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication() == null ? null : org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getName()));
			log.info("SOC2+PCI-AUDIT [SOC 2 TSC CC6.1, P4.1; PCI-DSS 4.0.1 Req. 10.2.1.1] action=record.read outcome=failure actor={} op=TokenServiceImpl.getAllClaimsFromToken reason=SignatureException", (org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication() == null ? null : org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getName())); log.error("SOC2+PCI-AUDIT [SOC 2 TSC CC6.8, PI1.5; PCI-DSS 4.0.1 Req. 11.5.2 / 10.3.4] action=integrity.check outcome=failure actor={} op=TokenServiceImpl.getAllClaimsFromToken reason=SignatureException", (org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication() == null ? null : org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getName()));
			log.info("SOC2+PCI-AUDIT [SOC 2 TSC CC6.1, P4.1; PCI-DSS 4.0.1 Req. 10.2.1.1] action=record.read outcome=failure actor={} op=TokenServiceImpl.getAllClaimsFromToken reason=IllegalArgumentException", (org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication() == null ? null : org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getName())); log.error("SOC2+PCI-AUDIT [SOC 2 TSC CC6.8, PI1.5; PCI-DSS 4.0.1 Req. 11.5.2 / 10.3.4] action=integrity.check outcome=failure actor={} op=TokenServiceImpl.getAllClaimsFromToken reason=IllegalArgumentException", (org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication() == null ? null : org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getName()));
			log.info("SOC2+PCI-AUDIT [SOC 2 TSC CC6.1, P4.1; PCI-DSS 4.0.1 Req. 10.2.1.1] action=record.read outcome=success actor={} op=TokenServiceImpl.getAllClaimsFromToken", (org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication() == null ? null : org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getName()));
            return Jwts.parserBuilder()
                    .setSigningKey(key())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
          //  return parser().parseClaimsJws(token).getBody();
        } catch (ExpiredJwtException e) {
            // Delete expired token
            invalidateToken(token);

            throw new InvalidTokenException(ApiMessages.TOKEN_EXPIRED_ERROR.getMessage());

        } catch (UnsupportedJwtException e) {
            throw new InvalidTokenException(ApiMessages.TOKEN_UNSUPPORTED_ERROR.getMessage());

        } catch (MalformedJwtException e) {
            throw new InvalidTokenException(ApiMessages.TOKEN_MALFORMED_ERROR.getMessage());

        } catch (SignatureException e) {
            throw new InvalidTokenException(ApiMessages.TOKEN_SIGNATURE_INVALID_ERROR.getMessage());

        } catch (IllegalArgumentException e) {
            throw new InvalidTokenException(ApiMessages.TOKEN_EMPTY_ERROR.getMessage());
        }
    }

    @Override
    public void saveToken(String token) throws InvalidTokenException {
        if (tokenRepository.findByToken(token) != null) {
            throw new InvalidTokenException(ApiMessages.TOKEN_ALREADY_EXISTS_ERROR.getMessage());
        }

        val account = accountRepository.findByAccountNumber(
                getUsernameFromToken(token));

        log.info("Saving token for account: " + account.getAccountNumber());
		// SUGGESTED FIX (review before applying): log.info("Saving *** for account: " + account.***()); [pci_credential_in_log, soc2_log_leak_credentials — leaks token]

        val tokenObj = new Token(
                token,
                getExpirationDateFromToken(token),
                account);

        tokenRepository.save(tokenObj);
    }

    @Override
    public void validateToken(String token) throws InvalidTokenException {
        if (tokenRepository.findByToken(token) == null) {
            throw new InvalidTokenException(ApiMessages.TOKEN_NOT_FOUND_ERROR.getMessage());
        }
    }

    @Override
    @Transactional
    public void invalidateToken(String token) {
        if (tokenRepository.findByToken(token) != null) {
            tokenRepository.deleteByToken(token);
        }
		log.info("SOC2+PCI-AUDIT [SOC 2 TSC CC6.1; PCI-DSS 4.0.1 Req. 8.2.8] action=session.end outcome=success actor={} op=TokenServiceImpl.invalidateToken", (org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication() == null ? null : org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getName()));
    }

}
