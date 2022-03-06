(ns aoc.y2020.d02)

(defn solve [pred lines]
  (let [xf (comp
             (map (partial re-matches #"(\d+)-(\d+)\s+(.):\s+(.+)"))
             (map (fn [[_ a b c s]] [(Long/parseLong a) (Long/parseLong b) (first c) s]))
             (filter pred))]
    (count (into [] xf lines))))

(def part-1 (partial solve (fn [[min max c s]]
                             (<= min
                                 (get (frequencies s) c (dec min))
                                 max))))

(def part-2 (partial solve (fn [[a b c s]]
                             (->> [a b]
                                  (map dec)
                                  (map #(nth s %))
                                  (filter #(= c %))
                                  count
                                  (= 1)))))
