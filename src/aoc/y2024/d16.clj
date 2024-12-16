(ns aoc.y2024.d16
  (:require
    [aoc.util :as u]))

(defn parse-input [input]
  (u/str->grid input))

(defn floor? [grid pos]
  (or (= \. (get-in grid pos))
      (= \E (get-in grid pos))))

(defmulti next-steps (fn [_ {dir :dir}] dir))

(defmethod next-steps :up
  [grid {:keys [pos] :as reindeer}]
  (let [up (update pos 0 dec)
        right (update pos 1 inc)
        left (update pos 1 dec)]
    (cond-> #{}
            (floor? grid up) (conj (-> reindeer
                                       (assoc :pos up)
                                       (update :steps inc)))
            (floor? grid right) (conj (-> reindeer
                                          (assoc :dir :right)
                                          (assoc :pos right)
                                          (update :steps inc)
                                          (update :turns inc)))
            (floor? grid left) (conj (-> reindeer
                                         (assoc :dir :left)
                                         (assoc :pos left)
                                         (update :steps inc)
                                         (update :turns inc))))))

(defmethod next-steps :right
  [grid {:keys [pos] :as reindeer}]
  (let [right (update pos 1 inc)
        down (update pos 0 inc)
        up (update pos 0 dec)]
    (cond-> #{}
            (floor? grid right) (conj (-> reindeer
                                          (assoc :pos right)
                                          (update :steps inc)))
            (floor? grid down) (conj (-> reindeer
                                         (assoc :dir :down)
                                         (assoc :pos down)
                                         (update :steps inc)
                                         (update :turns inc)))
            (floor? grid up) (conj (-> reindeer
                                       (assoc :dir :up)
                                       (assoc :pos up)
                                       (update :steps inc)
                                       (update :turns inc))))))

(defmethod next-steps :down
  [grid {:keys [pos] :as reindeer}]
  (let [down (update pos 0 inc)
        left (update pos 1 dec)
        right (update pos 1 inc)]
    (cond-> #{}
            (floor? grid down) (conj (-> reindeer
                                         (assoc :pos down)
                                         (update :steps inc)))
            (floor? grid left) (conj (-> reindeer
                                         (assoc :dir :left)
                                         (assoc :pos left)
                                         (update :steps inc)
                                         (update :turns inc)))
            (floor? grid right) (conj (-> reindeer
                                          (assoc :dir :right)
                                          (assoc :pos right)
                                          (update :steps inc)
                                          (update :turns inc))))))

(defmethod next-steps :left
  [grid {:keys [pos] :as reindeer}]
  (let [left (update pos 1 dec)
        up (update pos 0 dec)
        down (update pos 0 inc)]
    (cond-> #{}
            (floor? grid left) (conj (-> reindeer
                                         (assoc :pos left)
                                         (update :steps inc)))
            (floor? grid up) (conj (-> reindeer
                                       (assoc :dir :up)
                                       (assoc :pos up)
                                       (update :steps inc)
                                       (update :turns inc)))
            (floor? grid down) (conj (-> reindeer
                                         (assoc :dir :down)
                                         (assoc :pos down)
                                         (update :steps inc)
                                         (update :turns inc))))))

(defn score [goal {:keys [pos steps turns]}]
  (+ steps
     (* 1000 turns)
     (u/manhattan-distance goal pos)))

(defn score-comparator [goal a b]
  (< (score goal a) (score goal b)))

(defn reconstruct-path [came-from from]
  (loop [from from
         path []]
    (if (nil? from)
      (-> path reverse vec)
      (recur (came-from from) (conj path from)))))

(defn print-grid [{:keys [grid came-from] :as state} current]
  (let [on-path? (into #{} (reconstruct-path came-from current))]
    [current on-path?]
    (doseq [row (range (u/grid-height grid))]
      (doseq [col (range (u/grid-width grid))]
        (let [pos [row col]]
          (print
            (cond
              (contains? came-from pos)
              \*
              #_#_#_#_(= current pos)
              \@
              (on-path? pos)
              \*
              :else
              (get-in grid pos)))))
      (println)))
  state)

(defn a* [{:keys [grid goal fringe g] :as state}]
  (let [[current] (sort (partial score-comparator goal) fringe)
        state' (update state :fringe disj current)]
    (if (= (:pos current) goal)
      (assoc state :done? true :score (+ (* 1000 (:turns current)) (:steps current)))
      (let [candidates (next-steps grid current)]
        (if (seq candidates)
          (reduce (fn [result {:keys [pos steps turns] :as reindeer}]
                    (let [old-score (get g pos Long/MAX_VALUE)
                          new-score (+ (* 1000 turns) steps)]
                      (if (< new-score old-score)
                        (-> result
                            (assoc-in [:g pos] new-score)
                            (update :fringe conj reindeer))
                        result)))
                  state'
                  candidates)
          state')))))

(defn part-1 [input]
  (let [grid (parse-input input)
        start (u/pos-of #(= % \S) grid)
        goal (u/pos-of #(= % \E) grid)
        state {:grid grid
               :start start
               :goal goal
               :fringe #{{:pos start :dir :right :steps 0 :turns 0}}
               :g {start 0}}]
    (->> state
         (iterate a*)
         (drop-while (complement :done?))
         first
         :score)))

(defn score2 [{:keys [steps turns]}]
  (+ (* 1000 turns) steps))

(defn extend-path [grid target path]
  (let [candidates (->> (next-steps grid (peek path))
                        (filter #(<= (score2 %) target)))]
    (when-not (empty? candidates)
      (map #(conj path %) candidates))))

(defn winning-path? [target goal path]
  (and (= (score2 path) target)
       (= goal (:pos path))))

(defn b* [{:keys [grid goal target paths] :as state}]
  (let [paths' (mapcat #(extend-path grid target %) paths)
        {winners true paths' false} (group-by #(winning-path? target goal (peek %)) paths')
        state' (assoc state :winners (into (:winners state) winners))]
    (if (seq paths')
      (assoc state' :paths paths')
      (assoc state' :done? true :paths nil))))

(defn part-2 [input n]
  (let [grid (parse-input input)
        start (u/pos-of #(= % \S) grid)
        goal (u/pos-of #(= % \E) grid)
        state {:grid grid
               :start start
               :goal goal
               :target (part-1 input)
               :winners []
               :paths [[{:pos start :dir :right :steps 0 :turns 0}]]}]
    (->> state
         (iterate b*)
         (drop-while (complement :done?))
         first
         :winners
         (into #{} (mapcat (partial map :pos)))
         count)))

(comment
  (require 'hashp.core)
  (require '[aoc.util :as u])
  (let [in (u/input 2024 16 #_"example2")]
    (part-2 in 1)
    #_(parse-input in)))
