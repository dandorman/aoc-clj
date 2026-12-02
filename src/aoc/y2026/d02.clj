(ns aoc.y2026.d02
  (:require
    [clojure.string :as str]))

(defn part-1 [input]
  (:distance (reduce (fn [{:keys [distance rainbow]} letter]
                       (let [skip-first? (= (first rainbow) letter)]
                         (loop [rainbow (cond-> rainbow skip-first? rest)
                                distance (cond-> distance skip-first? inc)]
                           (if (= (first rainbow) letter)
                             {:rainbow rainbow :distance distance}
                             (recur (rest rainbow) (inc distance))))))
                     {:distance 0
                      :rainbow (cycle "roygbv")}
                     (str/trim-newline input))))

(defn part-2 [input]
  (loop [freqs (-> input str/trim-newline frequencies)
         rainbow "roygbv"
         distance 0]
    (if (empty? freqs)
      distance
      (let [current (first rainbow)
            freqs' (dissoc freqs current)
            distance' (+ distance (* 6 (get freqs current)))
            dist-to-next-farthest (->> (range 5 1 -1)
                                       (keep (fn [i]
                                               (when (contains? freqs' (nth rainbow i))
                                                 i)))
                                       first)
            rainbow' (if dist-to-next-farthest
                       (str (subs rainbow dist-to-next-farthest) (subs rainbow 0 dist-to-next-farthest))
                       rainbow)]
        (recur (cond-> freqs' dist-to-next-farthest (update (first rainbow') dec))
               rainbow'
               (+ distance' (or dist-to-next-farthest 0)))))))
