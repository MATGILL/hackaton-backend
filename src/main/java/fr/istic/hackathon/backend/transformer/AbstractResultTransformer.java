package fr.istic.hackathon.backend.transformer;

import jakarta.annotation.Nonnull;
import org.hibernate.query.Query;
import org.hibernate.query.ResultListTransformer;
import org.hibernate.query.TupleTransformer;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public abstract class AbstractResultTransformer<T> implements TupleTransformer<T>, ResultListTransformer<T> {
    @Nonnull
    protected final Map<String, Integer> aliasToIndexMap = new LinkedHashMap<>();

    @SuppressWarnings("NonConstantLogger")
    @Nonnull
    private final Logger logger;
    protected Object[] tuples;

    protected AbstractResultTransformer(@Nonnull Logger logger) {
        this.logger = logger;
    }


    /**
     * small utility methods to build a map that associate the column aliases and the index where the column value is
     * located in the object tuple array.
     * use the link above for more details
     *
     * @param aliases aliases names
     */
    private void buildAliasToIndexMap(@Nonnull String[] aliases) {
        Objects.requireNonNull(aliases);
        if (!aliasToIndexMap.isEmpty()) {
            return;
        }

        for (int i = 0; i < aliases.length; i++) {
            aliasToIndexMap.put(aliases[i], i);
        }

        logger.fine(() -> "buildAliasToIndexMap %s".formatted(aliasToIndexMap.entrySet().stream()
                .map(entry -> " key = " + entry.getKey() + " index = " + entry.getValue())
                .collect(Collectors.joining(", ", "{", "}"))));
    }


    private void logTuples(@Nonnull Object[] tuples, @Nonnull String[] aliases) {
        if (logger.isLoggable(Level.FINE)) {
            if (tuples.length != aliases.length) {
                throw new IllegalArgumentException("Tuples length and aliases length should be equals (%d,%d)".formatted(tuples.length,
                        aliases.length));
            }
            if (tuples.length == 0) {
                logger.fine("transforming Tuples : Empty");
                return;
            }
            final StringBuilder tuplesStrBuilder = new StringBuilder("{");
            for (int i = 0; i < tuples.length; i++) {
                tuplesStrBuilder.append(aliases[i])
                        .append("=")
                        .append(tuples[i])
                        .append(", ");
            }
            tuplesStrBuilder.replace(tuplesStrBuilder.length() - 2, tuplesStrBuilder.length(), "}");
            logger.fine("transforming Tuple : %s".formatted(tuplesStrBuilder));
        }
    }

    /**
     * Method to transform an array of object representing a database row into the final object or an intermediary one.
     * The array is held by the "tuples" variable, and will be filled with the current database row.
     * To give more concrete example,
     * you could take the array[0] which would then let say give you a string representing the name of the user,
     * and take the array[1] which would represent the age, cast them into the proper type (remember the array is an array of object),
     * and construct a new UserNameWithAge().
     * You could also store the number of previously processed users into a class variable, to assign it as an id of user.
     * For example, you define int numberOfUser, and construct your user like this: new User(++numberOfUser, name, age)
     * <p>
     * Fortunately, this class provides you {@link #getTupleValue(String, Class)}
     * that allow you to get a value from the name of the column or the alias of the request
     *
     * @return the constructed object
     */
    protected abstract T transformTuple();

    /**
     * Method to transform the list of object produced once every tuple have been processed with {@link #transformTuple()}.
     * Usually for simple cases, you want to return the list without applying any changes,
     * but you also could want to let say sort them, or taking the example of the description of the method {@link #transformTuple()},
     * want to add to your variable user the average age that you will have stored in a global variable to your class.
     *
     * @param list the list of already transformed database row.
     * @return the list to give when {@link Query#getResultList()} is called
     */
    @Override
    public abstract List<T> transformList(@Nonnull List<T> list);

    @Override
    public final T transformTuple(@Nonnull Object[] tuples, @Nonnull String[] aliases) {
        logTuples(tuples, aliases);
        buildAliasToIndexMap(aliases);
        this.tuples = tuples;
        return transformTuple();
    }

    protected <TupleValueType> TupleValueType getTupleValue(@Nonnull String aliasName, @Nonnull Class<TupleValueType> tClass) {
        return tClass.cast(tuples[aliasToIndexMap.get(Objects.requireNonNull(aliasName))]);
    }
}
