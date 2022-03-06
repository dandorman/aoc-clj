(ns aoc.y2020.d10)

(defn part-1 [input]
  (let [input (-> input (conj 0) (conj (+ 3 (apply max input))))
        freqs (->> input
                   sort
                   (into [])
                   (partition 2 1)
                   (map (fn [[a b]] (- b a)))
                   frequencies)]
    (* (get freqs 1) (get freqs 3))))

(defn clusters [numbers]
  (loop [[fst & rst] (sort numbers)
         group [0]
         groups []]
    (cond
      (nil? fst) (conj groups group)
      (< 1 (- fst (peek group))) (recur rst [fst] (conj groups group))
      :else (recur rst (conj group fst) groups))))

(defn combinations [numbers]
  (let [[fst & rst] numbers
        others (->> (range 0 3)
                    (map #(drop % rst))
                    (remove empty?)
                    (map combinations)
                    (mapcat identity))]
    (if (seq others)
      (map #(conj % fst) others)
      [numbers])))

(defn part-2 [numbers]
  (->> numbers
       clusters
       (filter #(< 2 (count %)))
       (map #(count (into #{} (combinations %))))
       (reduce *)))
