(ns aoc.y2021.d23
  (:require [clojure.string :as str]))

(declare example-input)

(defn parse-input [input]
  (let [[_ _ one two] (str/split-lines input)
        [a b c d] (map (comp keyword str/lower-case) (re-seq #"[ABCD]" one))
        [e f g h] (map (comp keyword str/lower-case) (re-seq #"[ABCD]" two))]
    {[2 1] a
     [2 2] e
     [4 1] b
     [4 2] f
     [6 1] c
     [6 2] g
     [8 1] d
     [8 2] h}))

(defn done? [locs]
  (= locs {[2 1] :a
           [2 2] :a
           [4 1] :b
           [4 2] :b
           [6 1] :c
           [6 2] :c
           [8 1] :d
           [8 2] :d}))

(defn abs [n] (Math/abs n))

(def step-cost {:a 1
                :b 10
                :c 100
                :d 1000})

(defn cost [locs [x y :as loc]]
  (let [kind (locs loc)
        [x' _] ({:a [2 2]
                 :b [4 2]
                 :c [6 2]
                 :d [8 2]}
                kind)]
    (* (step-cost kind)
       (+ y
          (abs (- x' x))
          2))))

(defn full-cost [locs]
  (transduce
    (map (partial cost locs))
    +
    0
    (keys locs)))

(defn check-left [moves locs [x y :as pos]]
  (let [left (dec x)]
    (if (and (zero? y) (< 0 left) (nil? (locs [left y])))
      (conj moves {:from [x y] :to [left y] :cost (step-cost (locs pos))})
      moves)))

(defn check-right [moves locs [x y :as pos]]
  (let [right (inc x)]
    (if (and (zero? y) (< right 10) (nil? (locs [right y])))
      (conj moves {:from [x y] :to [right y] :cost (step-cost (locs pos))})
      moves)))

(defn check-up [moves locs [x y :as pos]]
  (let [up (dec y)]
    (if (and (< 0 y) (#{2 4 6 8} x) (nil? (locs [x up])))
      (conj moves {:from [x y] :to [x up] :cost (step-cost (locs pos))})
      moves)))

(defn check-down [moves locs [x y :as pos]]
  (let [down (inc y)]
    (if (and (< y 2) (#{2 4 6 8} x) (nil? (locs [x down])))
      (conj moves {:from [x y] :to [x down] :cost (step-cost (locs pos))})
      moves)))

(defn available-moves
  ([locs]
   (mapcat #(available-moves locs %) (keys locs)))
  ([locs loc]
   (-> #{}
       (check-left locs loc)
       (check-right locs loc)
       (check-up locs loc)
       (check-down locs loc))))

(defn make-move [locs {:keys [from to]}]
  (-> locs
      (dissoc from)
      (assoc to (locs from))))

(defn path [came-from locs]
  :done)

(defn a* [{:keys [came-from fringe] :as state}]
  #_(println :fringe-size (count fringe))
  (if (< (:juice state) 1)
    state
    (if (seq fringe)
      (let [current (->> fringe
                         (sort-by (:f state))
                         reverse
                         first)]
        #_#_(render current)
        (println)
        (if (done? current)
          (path came-from current)
          (let [moves (available-moves current)
                state (reduce (fn [{:keys [g] :as state} move]
                                (let [locs (make-move current move)
                                      step (step-cost (current (:from move)))
                                      g-score (+ (g current) step)]
                                  (if (< g-score (get g locs ##Inf))
                                    (-> state
                                        (assoc-in [:g locs] g-score)
                                        (assoc-in [:f locs] (+ g-score (full-cost locs)))
                                        (assoc-in [:came-from locs] current)
                                        (update :fringe conj locs))
                                    state)))
                              state
                              moves)]
            (recur (-> state
                       (update :fringe disj current)
                       (update :juice (fnil dec 0)))))))
      (throw (ex-info "no valid path" {})))))

(let [[cool [a & b]] (first {:a []})]
  (if a
    :cool
    :lame))

(contains? {:a 1} :a)

(merge-with #(into %1 %2) (sorted-map 1 []) {0 [1], 1 [2 3]})

(update {} :a (fnil conj []) 1)

(into #{} [1 2 3])

(update {:a [1]} :a subvec 1)

(rand)

(defn go [seen? cost->states]
  (let [[cost [state & _]] (first cost->states)]
    (when (and state (< (rand) 0.0001))
      (println "welp!")
      (render state)
      (println)
      #_(throw (ex-info "boom!" {:state state :seen? (count seen?) :cost cost :cost->states (count cost->states)})))
    (if state
      (if (done? state)
        cost
        (let [cost->states (update cost->states cost subvec 1)
              cost->states' (reduce (fn [c->s {cost' :cost :as move}]
                                      (let [new-state (make-move state move)]
                                        (if-not (seen? new-state)
                                          (update c->s (+ cost cost' (full-cost new-state)) (fnil conj []) new-state)
                                          c->s)))
                                    {}
                                    (available-moves state))]
          (recur
            (into seen? (flatten (vals cost->states')))
            (merge-with into cost->states cost->states'))))
      (recur seen? (dissoc cost->states cost)))))

(let [state (parse-input example-input)]
  (try
    (go #{state} (sorted-map 0 [state]))
    (catch Throwable t
      (ex-data t))))

(let [locs (parse-input example-input)]
  (->>
    (a* {:fringe    #{locs}
         :f         {locs (full-cost locs)}
         :g         {locs 0}
         :came-from {}
         :juice     1e4})
    :fringe
    first
    render))

(defn render [locs]
  (println "#############")
  (print \#)
  (doseq [x (range 0 11)]
    (print (-> (locs [x 0] ".") name str/upper-case)))
  (println \#)
  (print "###")
  (doseq [x [2 4 6 8]]
    (print (-> (locs [x 1] ".") name str/upper-case))
    (print \#))
  (println "##")
  (print "  #")
  (doseq [x [2 4 6 8]]
    (print (-> (locs [x 2] ".") name str/upper-case))
    (print \#))
  (println)
  (println "  #########"))

(full-cost (parse-input example-input))

(let [locs (parse-input example-input)
      moves (available-moves locs)]
  (doseq [locs' (map #(make-move locs %) moves)]
    (render locs')
    (println)))

(def example-input "#############\n#...........#\n###B#C#B#D###\n  #A#D#C#A#\n  #########")