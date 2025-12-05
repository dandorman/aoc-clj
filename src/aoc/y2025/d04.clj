(ns aoc.y2025.d04
  (:require
    [aoc.util :as u]))

(defn part-1 [input]
  (let [grid (u/str->grid input)]
    (->> grid
         u/grid-seq
         (filter (fn [[val pos]]
                   (and (= val \@)
                        (< (count (filter #(= % \@)
                                          (u/grid-neighbors grid pos)))
                           4))))
         count)))

(defn remove-rolls [{:keys [grid] :as state}]
  (let [{grid' :grid last-removed :removed}
        (reduce (fn [state [val pos]]
                  (if (and (= val \@)
                           (< (count (filter #(= % \@)
                                             (u/grid-neighbors grid pos)))
                              4))
                    (-> state
                        (update :grid assoc-in pos \.)
                        (update :removed inc))
                    state))
                {:grid grid :removed 0}
                (u/grid-seq grid))]
    (-> state
        (assoc :grid grid')
        (assoc :last-removed last-removed)
        (update :removed + last-removed))))

(defn part-2 [input]
  (let [grid (u/str->grid input)
        state {:grid grid :removed 0}]
    (->> state
         (iterate remove-rolls)
         (drop 1) ; always skip the initial state
         (drop-while #(not (zero? (:last-removed %))))
         first
         :removed)))

(comment
  (let [in (u/input 2025 4 "example")]
    (part-2 in)))
