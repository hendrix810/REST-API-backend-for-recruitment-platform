package com.backend.Services;
import com.backend.Entities.Domain.Candidate;
import com.backend.Entities.Domain.Company;
import com.backend.Entities.Domain.User;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.CopyObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;

import java.io.IOException;
import java.net.URI;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.StringJoiner;

import static com.backend.Enums.UserRole.candidate;

@Service
public class BucketService {
    private final S3Client publicBucket;
    private final S3Client privateBucket;
    private final S3Presigner privatePresigner;
    private static final String PUBLIC_BUCKET = "recruitmentplatform";
    private static final String PRIVATE_BUCKET = "recruitmentplatformprivate";

    private static final String CANDIDATE_AVATAR_PREFIX = "candidateAvt/";
    private static final String COMPANY_LOGO_PREFIX = "companyLogo/";
    private static final String CANDIDATE_CV_PREFIX = "candidateCv/";
    @Getter
    private final String domain;

    public BucketService(
            @Value("${cloudflare.api}") String api,
            @Value("${cloudflare.access-key}") String accessKey,
            @Value("${cloudflare.secret-key}") String secretKey,
            @Value("${cloudflare.custom-domain}") String customDomain,
            @Value("${cloudflare.public-development-url}") String pubDevelopmentUrl
            ) {
        if (customDomain!=null&&!customDomain.isBlank()) this.domain = ensureTrailingSlash(customDomain);
        else if (pubDevelopmentUrl != null && !pubDevelopmentUrl.isBlank()) this.domain = ensureTrailingSlash(pubDevelopmentUrl);
        else throw new RuntimeException("Không có domain, vui lòng thêm vào file .properties");

        AwsBasicCredentials credentials = AwsBasicCredentials.create(accessKey, secretKey);

        this.publicBucket = S3Client.builder()
                .endpointOverride(URI.create(api))
                .credentialsProvider(StaticCredentialsProvider.create(credentials))
                .region(Region.of("auto"))
                .build();

        this.privateBucket = S3Client.builder()
                .endpointOverride(URI.create(api))
                .credentialsProvider(StaticCredentialsProvider.create(credentials))
                .region(Region.of("auto"))
                .build();

        this.privatePresigner = S3Presigner.builder()
                .endpointOverride(URI.create(api))
                .credentialsProvider(StaticCredentialsProvider.create(credentials))
                .region(Region.of("auto"))
                .build();
    }

    private String ensureTrailingSlash(String url) {
        return url.endsWith("/") ? url : url + "/";
    }

    public String generatePresignedUrl(String objectKey) {
        if (objectKey == null || objectKey.isBlank()) return null;
        GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                .signatureDuration(Duration.ofMinutes(15))
                .getObjectRequest(b -> b.bucket(PRIVATE_BUCKET).key(objectKey))
                .build();
        return privatePresigner.presignGetObject(presignRequest).url().toString();
    }

    public String uploadAvatar(MultipartFile file, Candidate candidate) throws IOException {
        String objectKey = CANDIDATE_AVATAR_PREFIX + generateObjectKey(candidate);

        PutObjectRequest request = PutObjectRequest.builder()
                .bucket(PUBLIC_BUCKET)
                .key(objectKey)
                .contentType(file.getContentType())
                .build();

        publicBucket.putObject(
                request,
                RequestBody.fromInputStream(file.getInputStream(), file.getSize())
        );

        return objectKey;
    }

    public String uploadAvatar(MultipartFile file, Company company) throws IOException {
        String objectKey =
                COMPANY_LOGO_PREFIX +
                        generateObjectKey(company);

        PutObjectRequest request = PutObjectRequest.builder()
                .bucket(PUBLIC_BUCKET)
                .key(objectKey)
                .contentType(file.getContentType())
                .build();

        publicBucket.putObject(
                request,
                RequestBody.fromInputStream(file.getInputStream(), file.getSize())
        );

        return objectKey;
    }

    public String uploadCv(MultipartFile file, Candidate candidate) throws IOException {
        String objectKey = CANDIDATE_CV_PREFIX + generateObjectKeyForCv(candidate);

        PutObjectRequest request = PutObjectRequest.builder()
                .bucket(PRIVATE_BUCKET)
                .key(objectKey)
                .contentType(file.getContentType())
                .build();

        privateBucket.putObject(
                request,
                RequestBody.fromInputStream(file.getInputStream(), file.getSize())
        );

        return objectKey;
    }
    public String uploadCv(MultipartFile file, Candidate candidate, int jobId) throws IOException {
        String objectKey = CANDIDATE_CV_PREFIX + generateObjectKeyForCv(file, candidate, jobId);

        PutObjectRequest request = PutObjectRequest.builder()
                .bucket(PRIVATE_BUCKET)
                .key(objectKey)
                .contentType(file.getContentType())
                .build();

        privateBucket.putObject(
                request,
                RequestBody.fromInputStream(file.getInputStream(), file.getSize())
        );

        return objectKey;
    }

    public String copyCandidateCvToJobFolder(String objectKey, int jobId) {
        String destinationKey = CANDIDATE_CV_PREFIX + "JobNo" + jobId + "/" + objectKey.substring(CANDIDATE_CV_PREFIX.length());
        CopyObjectRequest request = CopyObjectRequest.builder()
                .sourceBucket(PRIVATE_BUCKET)
                .sourceKey(objectKey)
                .destinationBucket(PRIVATE_BUCKET)
                .destinationKey(destinationKey)
                .build();

        privateBucket.copyObject(request);

        return destinationKey;
    }

    public String generateObjectKey(Company company) {
        StringJoiner result = new StringJoiner(".");
        result.add("avatar");
        result.add(String.valueOf("uid"+company.getUserId()));
        result.add(String.valueOf("comid"+company.getId()));
        return result.toString();
    }

    public String generateObjectKey(Candidate candidate) {
        StringJoiner result = new StringJoiner(".");
        result.add("avatar");
        result.add(String.valueOf("uid"+candidate.getUserId()));
        result.add(String.valueOf("canid"+candidate.getId()));
        return result.toString();
    }

    public String generateObjectKeyForCv(Candidate candidate) {
        StringJoiner result = new StringJoiner(".");
        result.add("profile");
        result.add(String.valueOf("uid"+candidate.getUserId()));
        result.add(String.valueOf("canid"+candidate.getId()));
        return result.toString();
    }
    public String generateObjectKeyForCv(MultipartFile file, Candidate candidate,int jobId) {
        StringJoiner result = new StringJoiner(".");
        result.add("JobNo"+String.valueOf(jobId)+"/");
        result.add(String.valueOf("uid"+candidate.getUserId()));
        result.add(String.valueOf("canid"+candidate.getId()));
        result.add(file.getContentType());
        result.add(String.valueOf(Instant.now()));
        return result.toString();
    }
//    public String generateObjectKeyForApplycationCv(String path) {
//        StringJoiner result = new StringJoiner(".");
//        result.add("JobNo"+String.valueOf(jobId)+"/");
//        result.add(String.valueOf("uid"+candidate.getUserId()));
//        result.add(String.valueOf("canid"+candidate.getId()));
//        result.add(file.getContentType());
//        result.add(String.valueOf(Instant.now()));
//        return result.toString();
//    }
}
