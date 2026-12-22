
package me.gamma.cookies.util.collection;


import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;



public class MapUtils {

	/**
	 * Returns the value under the given key or stores def under the key and returns it. In each case there will be something stored under key after this
	 * operation.
	 * 
	 * @param <K> the key type of the map
	 * @param <V> the value type of the map
	 * @param map the map
	 * @param key the key
	 * @param def the default value
	 * @return the value in the map under key
	 */
	public static <K, V> V getOrStoreDefault(Map<K, V> map, K key, V def) {
		if(!map.containsKey(key))
			map.put(key, def);

		return map.get(key);
	}


	/**
	 * Returns the value under the given key or stores def under the key and returns it. In each case there will be something stored under key after this
	 * operation.
	 * 
	 * @param <K> the key type of the map
	 * @param <V> the value type of the map
	 * @param map the map
	 * @param key the key
	 * @param def the default value
	 * @return the value in the map under key
	 */
	public static <K, V> V getOrStoreDefault(Map<K, V> map, K key, Supplier<V> def) {
		if(!map.containsKey(key))
			map.put(key, def.get());

		return map.get(key);
	}


	/**
	 * Counts same elements of the list.
	 * 
	 * @param <K>
	 * @param list the list to be counted
	 * @return the counted map
	 */
	public static <K> Map<K, Integer> countList(List<K> list) {
		return countList(list, _ -> 1);
	}


	/**
	 * Counts the elements in the list.
	 * 
	 * @param <K>            the type of the elements
	 * @param list           the list to count
	 * @param elementCounter returns the amount of an element
	 * @return the counted map
	 */
	public static <K> Map<K, Integer> countList(List<K> list, ToIntFunction<K> elementCounter) {
		return countList(list, Function.identity(), elementCounter);
	}


	/**
	 * Counts the elements in the given list. The key function returns a key so that elements of the same type but different amounts will still be mapped
	 * to the same type.
	 * 
	 * @param <T>            the type of the element
	 * @param <K>            the type of the counting objects
	 * @param list           the list to count
	 * @param keyFunction    returns a key type for elements of different amounts
	 * @param elementCounter returns the amount of an element
	 * @return the counted map
	 */
	public static <T, K> Map<K, Integer> countList(List<T> list, Function<T, K> keyFunction, ToIntFunction<T> elementCounter) {
		Map<K, Integer> map = new HashMap<>();
		for(T t : list)
			map.merge(keyFunction.apply(t), elementCounter.applyAsInt(t), Integer::sum);
		return map;
	}

}
