(ns aoc.y2020.d18)

(def digits {\0 0 \1 1 \2 2 \3 3 \4 4 \5 5 \6 6 \7 7 \8 8 \9 9})

(def operators {\+ + \* *})

(defn processor [reduce-stack]
  (fn process
    ([chars]
     (process chars []))
    ([chars stack]
     (if (seq chars)
       (let [[c & chars] chars]
         (cond
           (= c \space) (recur chars stack)
           (digits c) (recur chars (conj stack (digits c)))
           (operators c) (recur chars (conj stack c))
           (= c \() (let [[result chars'] (process chars)]
                      (recur chars' (conj stack result)))
           (= c \)) [(reduce-stack stack) chars]
           :else (throw (ex-info "invalid character" {:char c :chars chars :stack stack}))))
       (reduce-stack stack)))))

(defn left-to-right [stack]
  (if (= 1 (count stack))
    (first stack)
    (let [[a op b & rst] stack]
      (recur (cons ((operators op) a b) rst)))))

(defn part-1 [input]
  (->> input
       (map (processor left-to-right))
       (reduce +)))

(defn add-then-multiply [stack]
  (->> [[] stack]
       (iterate (fn [[seen remaining]]
                  (let [[a op & [b & rst :as b+rst]] remaining]
                    (cond
                      (nil? op) [(conj seen a), nil]
                      (= op \+) [seen, (cons (+ a b) rst)]
                      :else [(conj seen a op), b+rst]))))
       (drop-while (fn [[_ remaining]] (seq remaining)))
       ffirst
       (remove #{\*})
       (reduce *)))

(defn part-2 [input]
  (->> input
       (map (processor add-then-multiply))
       (reduce +)))
