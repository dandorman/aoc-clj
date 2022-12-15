(ns aoc.y2022.d12
  (:require
    [clojure.string :as str]))

(defn coords-of [grid target]
  (let [[row-idx row] (->> grid
                           (map-indexed (fn [i r] [i r]))
                           (filter (fn [[_ r]] ((set r) target)))
                           first)
        [col-idx _] (->> row
                         (map-indexed (fn [i c] [i c]))
                         (filter (fn [[_ c]] (= c target)))
                         first)]
    [row-idx col-idx]))

(def char->elevation
  (let [c->e (->> (map char (take 26 (iterate inc (int \a))))
                  (map-indexed (fn [i c] [c i]))
                  (into {}))]
    (merge c->e {\S (get c->e \a)
                 \E (get c->e \z)})))

(defn parse-input [input]
  (let [rows (->> input
                  str/split-lines
                  (mapv (comp (partial into []) seq)))
        grid (mapv (partial mapv char->elevation) rows)]
    {:grid grid
     :start (coords-of rows \S)
     :goal (coords-of rows \E)}))

(defn neighbors [grid [row col :as pos]]
  (let [max-elevation (inc (get-in grid pos))]
    (filter #(<= (get-in grid % ##Inf) max-elevation)
            [[(dec row) col]
             [(inc row) col]
             [row (dec col)]
             [row (inc col)]])))

(defn path [came-from current]
  (->> current
       (iterate came-from)
       (take-while identity)
       (reverse)))

(defn a*
  ([{:keys [grid start goal]}]
   (let [[goal-row goal-col] goal
         h (fn [[row col]] (+ (abs (- goal-row row)) (abs (- goal-col col))))]
     (a* grid
         goal
         {}
         {}
         {start 0}
         h
         [start])))
  ([grid goal came-from f g h fringe]
   (if (seq fringe)
     (let [current (first fringe)]
       (if (= goal current)
         (path came-from current)
         (let [nbr->cost (->> (neighbors grid current)
                              (into {}
                                    (comp
                                      (map (fn [nbr] [nbr (+ (g current) (- 26 (get-in grid nbr)))]))
                                      (filter (fn [[nbr cost]] (< cost (get g nbr ##Inf)))))))
               g (reduce-kv (fn [g nbr cost] (assoc g nbr cost)) g nbr->cost)
               nbrs (keys nbr->cost)
               f (reduce (fn [f nbr] (assoc f nbr (+ (g nbr) (h nbr)))) f nbrs)
               came-from (reduce #(assoc %1 %2 current) came-from nbrs)
               fringe (->> (concat (rest fringe) nbrs)
                           (sort-by f))]
           (recur grid goal came-from f g h fringe))))
     (throw (ex-info "no valid path" {})))))

(defn part-1 [input]
  (-> input
      parse-input
      a*
      count
      dec))

(defn part-2 [input]
  (let [{:keys [grid] :as state} (parse-input input)
        starts (for [row (range (count grid))
                     col (range (count (nth grid row)))
                     :let [pos [row col]]
                     :when (= (get-in grid pos) 0)]
                 pos)
        steps (map (fn [start]
                     (try
                       (-> (assoc state :start start)
                           a*
                           count
                           dec)
                       (catch Throwable _
                         ##Inf)))
                   starts)]
    (apply min steps)))
