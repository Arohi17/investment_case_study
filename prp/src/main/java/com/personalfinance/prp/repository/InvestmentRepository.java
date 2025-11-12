
package com.personalfinance.prp.repository;

import com.arangodb.ArangoCursor;
import com.arangodb.ArangoDatabase;
import com.arangodb.entity.BaseDocument;
import com.arangodb.model.AqlQueryOptions;
import com.personalfinance.prp.constant.AppConstant;
import com.personalfinance.prp.model.AssetType;
import com.personalfinance.prp.model.Investment;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.*;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Repository
public class InvestmentRepository {

    private final ArangoDatabase database;

    public InvestmentRepository(ArangoDatabase database) {
        this.database = database;
        try {
            if (!database.collection(AppConstant.INVESTMENT_COLLECTION).exists()) {
                database.createCollection(AppConstant.INVESTMENT_COLLECTION);
            }
        }
        catch (Exception ignored) {}
    }

    public Investment save(Investment investment) {
        BaseDocument doc = new BaseDocument();
        doc.addAttribute("userId", investment.getUserId());
        doc.addAttribute("name", investment.getName());
        doc.addAttribute("investmentValue", investment.getInvestmentValue());
        doc.addAttribute("currentValue", investment.getCurrentValue());
        doc.addAttribute("assetType", investment.getAssetType() != null ? investment.getAssetType().name() : null);

        Instant now = Instant.now();
        doc.addAttribute("createdAt", now.toString());
        doc.addAttribute("updatedAt", now.toString());

        var createdEntity = database.collection(AppConstant.INVESTMENT_COLLECTION).insertDocument(doc);

        investment.setKey(createdEntity.getKey());
        investment.setId(createdEntity.getId());
        investment.setCreatedAt(Timestamp.from(now));
        investment.setUpdatedAt(Timestamp.from(now));

        return investment;
    }

    public List<Investment> findAll() {
        String query = "FOR i IN " + AppConstant.INVESTMENT_COLLECTION + " RETURN i";
        ArangoCursor<BaseDocument> cursor = database.query(
                query,
                BaseDocument.class,
                null,
                new AqlQueryOptions());

        List<Investment> investments = new ArrayList<>();
        cursor.forEachRemaining(doc -> investments.add(mapToInvestment(doc)));
        return investments;
    }

    public List<Investment> findByUserId(String userId) {
        String query = "FOR i IN " + AppConstant.INVESTMENT_COLLECTION +
                " FILTER i.userId == @userId " +
                " SORT i.createdAt DESC " +
                " RETURN i";

        Map<String, Object> bindVars = Map.of("userId", userId);

        ArangoCursor<BaseDocument> cursor = database.query(query, BaseDocument.class, bindVars, new AqlQueryOptions());

        List<Investment> investments = new ArrayList<>();
        cursor.forEachRemaining(doc -> investments.add(mapToInvestment(doc)));
        return investments;
    }

    public Investment findByKey(String key, String userId) {
        String query = "FOR i IN " + AppConstant.INVESTMENT_COLLECTION +
                " FILTER i._key == @key AND i.userId == @userId RETURN i";

        Map<String, Object> bindVars = Map.of("key", key, "userId", userId);

        ArangoCursor<BaseDocument> cursor = database.query(
                query,
                BaseDocument.class,
                bindVars,
                new AqlQueryOptions());

        if (!cursor.hasNext()) {
            throw new ResponseStatusException(NOT_FOUND, "Investment not found");
        }

        return mapToInvestment(cursor.next());
    }

    public Investment update(String key, Investment updatedInvestment, String userId) {
        Investment existing = findByKey(key, userId);
        BaseDocument doc = database.collection(AppConstant.INVESTMENT_COLLECTION).getDocument(key, BaseDocument.class);

        if (doc == null) {
            throw new ResponseStatusException(NOT_FOUND, "Investment not found");
        }

        if (updatedInvestment.getInvestmentValue() != null) doc.addAttribute("investmentValue", updatedInvestment.getInvestmentValue());
        if (updatedInvestment.getCurrentValue() != null) doc.addAttribute("currentValue", updatedInvestment.getCurrentValue());
        if (updatedInvestment.getName() != null) doc.addAttribute("name", updatedInvestment.getName());
        if (updatedInvestment.getAssetType() != null) doc.addAttribute("assetType", updatedInvestment.getAssetType().name());

        doc.addAttribute("updatedAt", Instant.now().toString());

        database.collection(AppConstant.INVESTMENT_COLLECTION).updateDocument(key, doc);

        BaseDocument fresh = database.collection(AppConstant.INVESTMENT_COLLECTION).getDocument(key, BaseDocument.class);
        return mapToInvestment(fresh);
    }

    public void deleteByKey(String key, String userId) {
        findByKey(key, userId);
        database.collection(AppConstant.INVESTMENT_COLLECTION).deleteDocument(key);
    }

    private Double toDouble(Object value) {
        if (value == null)
            return null;
        if (value instanceof Number)
            return ((Number) value).doubleValue();
        try {
            return Double.parseDouble(value.toString());
        }
        catch (Exception e)
        {
            return null;
        }
    }

    private Timestamp toTimestamp(Object value) {
        if (value == null)
            return null;
        try {
            Instant instant = Instant.parse(value.toString());
            return Timestamp.from(instant);
        }
        catch (Exception e)
        {
            try
            {
                long epoch = Long.parseLong(value.toString());
                return new Timestamp(epoch);
            }
            catch (Exception ignored) {
                return null;
            }
        }
    }

    private Investment mapToInvestment(BaseDocument doc) {
        if (doc == null) return null;

        Investment investment = new Investment();
        investment.setKey(doc.getKey());
        investment.setId(doc.getId());
        investment.setUserId((String) doc.getAttribute("userId"));
        investment.setName((String) doc.getAttribute("name"));
        investment.setInvestmentValue(toDouble(doc.getAttribute("investmentValue")));
        investment.setCurrentValue(toDouble(doc.getAttribute("currentValue")));

        Object assetTypeValue = doc.getAttribute("assetType");
        if (assetTypeValue != null) {
            try {
                investment.setAssetType(AssetType.valueOf(assetTypeValue.toString()));
            }
            catch (IllegalArgumentException e) {
                investment.setAssetType(AssetType.OTHER);
            }
        }

        investment.setCreatedAt(toTimestamp(doc.getAttribute("createdAt")));
        investment.setUpdatedAt(toTimestamp(doc.getAttribute("updatedAt")));

        return investment;
    }
}
